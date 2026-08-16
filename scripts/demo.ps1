param(
    [string]$BaseUrl = "http://localhost"
)

$ErrorActionPreference = "Stop"
$trackingCode = "DEMO-" + [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$deviceId = "demo-sensor-" + [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()

$shipmentBody = @{
    trackingCode = $trackingCode
    productType = "VACCINE"
    originName = "Istanbul"
    destinationName = "Ankara"
    monitoringPolicy = @{
        minTemperature = 2
        maxTemperature = 8
        minHumidity = 30
        maxHumidity = 70
        allowedViolationSeconds = 3
        expectedTelemetryIntervalSeconds = 2
        lowBatteryThreshold = 20
        maxRouteDeviationMeters = 2000
        routePoints = @(
            @{ latitude = 41.015137; longitude = 28.979530 },
            @{ latitude = 39.933365; longitude = 32.859741 }
        )
    }
} | ConvertTo-Json -Depth 8

$shipment = Invoke-RestMethod -Method Post -Uri "$BaseUrl`:8081/api/v1/shipments" `
    -ContentType "application/json" -Body $shipmentBody
$shipmentId = $shipment.id

$deviceBody = @{ deviceId = $deviceId } | ConvertTo-Json
Invoke-RestMethod -Method Put -Uri "$BaseUrl`:8081/api/v1/shipments/$shipmentId/device" `
    -ContentType "application/json" -Body $deviceBody | Out-Null
Invoke-RestMethod -Method Post -Uri "$BaseUrl`:8081/api/v1/shipments/$shipmentId/start" | Out-Null

$simulationBody = @{
    shipmentId = $shipmentId
    deviceId = $deviceId
    scenario = "TEMPERATURE_VIOLATION"
    intervalMillis = 1000
    durationSeconds = 15
    seed = 42
} | ConvertTo-Json

$simulation = Invoke-RestMethod -Method Post -Uri "$BaseUrl`:8090/api/v1/simulations" `
    -ContentType "application/json" -Body $simulationBody

Start-Sleep -Seconds 12

$incidents = Invoke-RestMethod -Method Get `
    -Uri "$BaseUrl`:8084/api/v1/incidents?shipmentId=$shipmentId"
$latest = Invoke-RestMethod -Method Get `
    -Uri "$BaseUrl`:8083/api/v1/monitoring/shipments/$shipmentId/latest"
$summary = Invoke-RestMethod -Method Get `
    -Uri "$BaseUrl`:8085/api/v1/telemetry-history/shipments/$shipmentId/summary"

$result = [ordered]@{
    shipmentId = $shipmentId
    simulationId = $simulation.simulationId
    incidentCount = $incidents.totalElements
    latestTemperature = $latest.temperature
    historicalReadingCount = $summary.readingCount
}

$result | ConvertTo-Json

if ($incidents.totalElements -ne 1) {
    throw "Expected exactly one incident, found $($incidents.totalElements)"
}
