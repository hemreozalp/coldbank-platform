# ADR-0001: At-least-once event teslimatı

## Durum

Kabul edildi.

## Karar

Kafka consumer'ları at-least-once teslimat varsayımıyla çalışacak. Event envelope benzersiz `eventId` taşıyacak ve kalıcı consumer'lar veritabanı unique constraint, geçici state consumer'ları Redis idempotency anahtarı kullanacak.

## Sonuç

Consumer yeniden başlatma ve retry sırasında aynı event tekrar görülebilir; iş mantığı duplicate teslimatta aynı sonucu üretmelidir.

