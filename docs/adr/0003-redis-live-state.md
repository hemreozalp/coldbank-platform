# ADR 0003 — Redis yalnız canlı state içindir

## Karar

Redis; latest telemetry, policy cache’i, aktif violation state’i, heartbeat deadline ve 24 saatlik idempotency anahtarlarını tutar. Kalıcı kayıt kaynağı değildir.

## Sonuç

Monitoring düşük gecikmeyle karar verir. Redis kaybında canlı state yeniden oluşur; ham veri History Service PostgreSQL veritabanında kalır.
