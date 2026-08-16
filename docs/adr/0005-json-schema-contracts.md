# ADR 0005 — JSON Schema event sözleşmeleri

## Karar

Kafka eventleri sürümlü JSON Schema dosyalarıyla `contracts/events` altında tutulur. Ortak envelope kimlik, zaman, producer ve correlation alanlarını taşır.

## Sonuç

Servisler Java sınıflarını paylaşmadan entegre olur. Breaking değişiklik yeni topic/schema sürümü gerektirir.
