# ADR 0004 — Transactional outbox

## Karar

Shipment ve Incident eventleri domain transaction’ıyla aynı PostgreSQL transaction’ında `outbox_events` tablosuna yazılır. Publisher kayıtları batch ve `FOR UPDATE SKIP LOCKED` ile yayınlar.

## Sonuç

DB commit ile Kafka publish arasındaki dual-write boşluğu kapanır. Teslimat at-least-once olduğu için consumer idempotency zorunludur.
