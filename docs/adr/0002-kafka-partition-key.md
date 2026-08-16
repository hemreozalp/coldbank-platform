# ADR 0002 — Kafka partition key

## Karar

Bütün domain eventlerinde Kafka key olarak `shipmentId` kullanılır.

## Sonuç

Aynı sevkiyata ait eventler aynı partition’a gider ve kendi aralarındaki sıra korunur. Farklı sevkiyatlar üç partition üzerinde paralel işlenebilir.
