# ColdBank Platform

ColdBank Platform, sıcaklık kontrollü sevkiyatları simüle edilmiş IoT telemetrisiyle izleyen event-driven bir mikroservis backend’idir. Proje; Kafka at-least-once teslimat, Redis canlı state, servis başına PostgreSQL, idempotent consumer ve transactional outbox gibi üretim sistemlerinde karşılaşılan dağıtık sistem problemlerini gösterir.

## Mimari

```mermaid
flowchart LR
    SIM["Sensor Simulator :8090"] -->|HTTP| ING["Telemetry Ingestion :8082"]
    ING -->|telemetry.readings.v1| K[(Kafka)]
    SHIP["Shipment Service :8081"] -->|shipment.lifecycle.v1 / outbox| K
    K --> MON["Monitoring Service :8083"]
    MON <--> R[(Redis live state)]
    MON -->|monitoring.violations.v1| K
    K --> INC["Incident Service :8084"]
    K --> HIST["Telemetry History :8085"]
    SHIP --> SDB[(shipment-db)]
    INC --> IDB[(incident-db)]
    HIST --> TDB[(telemetry-db)]
    PROM[Prometheus] --> SHIP & ING & MON & INC & HIST & SIM
    GRAF[Grafana :3000] --> PROM
```

| Servis | Port | Veri altyapısı | Sorumluluk |
| --- | ---: | --- | --- |
| shipment-service | 8081 | shipment-db, Kafka | Sevkiyat yaşam döngüsü ve monitoring policy |
| telemetry-ingestion-service | 8082 | Kafka producer | Telemetri validasyonu ve Kafka acknowledgement |
| monitoring-service | 8083 | Kafka, Redis | Latest state, tolerans süresi, heartbeat ve ihlal kuralları |
| incident-service | 8084 | incident-db, Kafka | Incident açma, acknowledge ve resolve |
| telemetry-history-service | 8085 | telemetry-db, Kafka | Ham ölçüm geçmişi ve zaman aralığı özetleri |
| sensor-simulator | 8090 | HTTP | Tekrarlanabilir normal/hata senaryoları |

## Hızlı başlangıç

Gereksinimler: Docker Desktop ve Docker Compose.

```powershell
Copy-Item .env.example .env
# .env içindeki örnek parolaları yalnız yerel değerlerle değiştirin
docker compose up -d --build
docker compose ps
```

Servis readiness uçları `/actuator/health/readiness`, Prometheus metrikleri `/actuator/prometheus` altındadır. Prometheus `http://localhost:9090`, Grafana `http://localhost:3000` adresinden açılır.

Geliştirme sırasında tek servis testi:

```powershell
Set-Location monitoring-service
mvn test
```

CI altı servisin unit ve Testcontainers integration testlerini matris halinde çalıştırır.

## Ana demo akışı

1. `POST /api/v1/shipments` ile route ve monitoring policy oluşturun.
2. Device atayın ve `POST /api/v1/shipments/{id}/start` çağırın.
3. `POST /api/v1/simulations` ile `TEMPERATURE_VIOLATION` senaryosu başlatın.
4. `GET /api/v1/incidents?shipmentId={id}` ile tek incident oluştuğunu kontrol edin.
5. `GET /api/v1/monitoring/shipments/{id}/latest` ile canlı state’i görüntüleyin.
6. History readings ve summary uçlarından ham veriyi sorgulayın.

Simulator senaryoları: `NORMAL`, `TEMPERATURE_VIOLATION`, `HUMIDITY_VIOLATION`, `SENSOR_OFFLINE`, `LOW_BATTERY`, `DOOR_OPENED`, `ROUTE_DEVIATION`, `DUPLICATE_EVENTS`, `OUT_OF_ORDER_EVENTS`.

## Event ve tutarlılık modeli

- Topic key daima `shipmentId`; yerel topicler üç partition’dır.
- Consumer teslimatı at-least-once’dır. Reading, incident source event ve recovery event kimlikleriyle idempotency sağlanır.
- Shipment ve Incident eventleri DB transaction’ıyla aynı anda outbox’a yazılır; publisher batch + `SKIP LOCKED` kullanır.
- Consumer hataları 1, 5 ve 15 saniye sonra yeniden denenir; kalıcı veya malformed mesaj ilgili `.dlt` topicine gider.
- Redis yalnız geçici canlı state’tir. PostgreSQL servis bazında kalıcı kayıt kaynağıdır.
- Out-of-order ölçüm History Service’te saklanır, Monitoring latest state’ini geriye götürmez.

Event JSON Schema’ları `contracts/events`, HTTP OpenAPI sözleşmesi `contracts/openapi` altındadır. Mimari kararlar `docs/adr`, restart doğrulamaları `docs/resilience-tests.md` içindedir.

## Yük testi

`performance/ingestion-load.js`, 5 dakika boyunca 100 request/s gönderir:

```bash
k6 run -e SHIPMENT_ID=<uuid> -e DEVICE_ID=<device> performance/ingestion-load.js
```

16 Ağustos 2026 yerel Docker doğrulaması: 30.001 isteğin tamamı `202` aldı,
hata oranı `%0`, ortalama yanıt süresi `7,75 ms`, p95 `9,21 ms` ve maksimum
yanıt süresi `79,13 ms` olarak ölçüldü.

## Bilinen sınırlamalar

- v1’de frontend, authentication/authorization, API Gateway, Kubernetes ve gerçek SMS/e-posta yoktur.
- Sensör fiziksel cihaz değildir; HTTP tabanlı simulator tarafından üretilir.
- Redis restart sonrası eski live state korunmayabilir; kalıcı history etkilenmez.
- Tek broker ve replication factor 1 yalnız yerel geliştirme içindir.

## Git akışı

Geliştirmeler `feature/sprint-* → dev`; stabil sürümler `dev → main` pull request akışıyla ilerler.
