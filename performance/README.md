# Performance tests

`ingestion-load.js`, beş dakika boyunca saniyede 100 telemetri isteği üretir.

```bash
k6 run -e SHIPMENT_ID=<in-transit-shipment-uuid> -e DEVICE_ID=<assigned-device> performance/ingestion-load.js
```

Varsayılan eşikler hata oranını `%1` altında ve p95 HTTP süresini `500 ms` altında tutar.

## Doğrulanan sonuç

16 Ağustos 2026 tarihinde yerel Docker ortamında çalıştırılan tam senaryo:

- 30.001 istek, `100,005 request/s`
- Başarılı kontrol: `30.001/30.001`
- HTTP hata oranı: `%0`
- Ortalama yanıt süresi: `7,75 ms`
- p95 yanıt süresi: `9,21 ms`
- Maksimum yanıt süresi: `79,13 ms`
