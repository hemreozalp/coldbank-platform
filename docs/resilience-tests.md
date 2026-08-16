# Resilience Testleri

Bu kontroller tam platform `docker compose up -d` ile sağlıklı durumdayken uygulanır.

## Kafka restart

1. Aktif bir simülasyon başlatın ve `docker compose restart kafka` çalıştırın.
2. Kafka sağlıklı olduktan sonra bekleyen outbox kayıtlarının `published_at` aldığını doğrulayın.
3. Incident ve history tablolarında duplicate kayıt oluşmadığını kontrol edin.

## Redis restart

1. `docker compose restart redis` çalıştırın ve yeni telemetri gönderin.
2. Policy fallback’in Shipment Service üzerinden cache’i yeniden oluşturduğunu doğrulayın.

Redis canlı state tuttuğu için eski `latest` değerinin korunması garanti edilmez; ham ölçümler History Service’te kalıcıdır.

## PostgreSQL restart

1. İlgili DB container’ını yeniden başlatın.
2. Readiness endpointinin geçici olarak `DOWN`, bağlantı geri geldiğinde `UP` olduğunu doğrulayın.
3. Kafka retry/DLT ve outbox durumunu kontrol edin.

## Invariantlar

- Aynı `readingId` history tablosunda bir kez bulunur.
- Aynı `sourceEventId` tek incident oluşturur.
- Kafka kapalıyken lifecycle eventi outbox’ta kaybolmaz.
- Out-of-order telemetri history’de saklanır, Redis latest state’ini geriye götürmez.

## Doğrulama kaydı

16 Ağustos 2026 yerel Docker doğrulamasında:

- Kafka durdurulduktan sonra Shipment API transaction’ı başarıyla tamamlandı ve ilgili
  lifecycle eventi outbox’ta `published_at = null` durumunda görüldü.
- Kafka yeniden başladığında aynı outbox kaydı yayınlandı ve `published_at` dolduruldu.
- Redis ve telemetry PostgreSQL yeniden başlatıldı; Monitoring ve History readiness
  endpointleri bağımlılıklar geri geldikten sonra yeniden `UP` oldu.
- Yeniden başlatmalardan sonra altı Prometheus uygulama hedefi de `UP` durumunda kaldı.
