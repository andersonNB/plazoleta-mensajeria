# Muestra los SMS que Mensajeria publico y los saca de la cola.
param([string]$Carpeta = "$env:USERPROFILE\.aws\emulator")
. "$PSScriptRoot\entorno.ps1" -Carpeta $Carpeta
$url = 'https://127.0.0.1:9297/000000000000/sms-enviados'
$json = aws sqs receive-message --queue-url $url --max-number-of-messages 10 --wait-time-seconds 3 --output json
if ($LASTEXITCODE -ne 0) { Write-Host 'No se pudo leer la cola. Ejecuta iniciar.ps1'; exit 1 }
if (-not $json) { Write-Host 'No hay SMS nuevos.'; exit 0 }
foreach ($m in (($json -join "`n") | ConvertFrom-Json).Messages) {
    $sms = $m.Body | ConvertFrom-Json
    Write-Host "$($sms.Timestamp)  Para: $($sms.MessageAttributes.telefono.Value)  Mensaje: $($sms.Message)"
    aws sqs delete-message --queue-url $url --receipt-handle $m.ReceiptHandle
}
