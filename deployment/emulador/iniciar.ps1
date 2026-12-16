# Levanta aws-emulator en Docker y crea el topic SNS y la cola SQS de la HU-14.
# El emulador borra todo al detenerse: ejecuta este script cada vez que lo necesites.
param([string]$Carpeta = "$env:USERPROFILE\.aws\emulator")

$docker = 'aws-emulator-plazoleta'
$topic = 'arn:aws:sns:us-east-1:000000000000:pedido-listo'
$cola = 'arn:aws:sqs:us-east-1:000000000000:sms-enviados'

function Assert-Ok($paso) { if ($LASTEXITCODE -ne 0) { Write-Host "Fallo: $paso"; exit 1 } }

docker info --format '{{.ServerVersion}}' | Out-Null
Assert-Ok 'Docker no responde. Abre Docker Desktop y vuelve a intentar.'

if (-not (docker images -q aws-emulator)) {
    docker build -t aws-emulator $PSScriptRoot
    Assert-Ok 'construir la imagen'
}

if (docker ps -aq --filter "name=^$docker$") { docker rm -f $docker | Out-Null }
New-Item -ItemType Directory -Force $Carpeta | Out-Null
docker run -d --name $docker --memory=2g -p 127.0.0.1:9297:9297 -v "${Carpeta}:/home/emulator/.aws/emulator" aws-emulator --telemetry off | Out-Null
Assert-Ok 'iniciar el contenedor'

$listo = $false
foreach ($i in 1..30) {
    if ((curl.exe -sk https://127.0.0.1:9297/__admin/health) -eq 'ok') { $listo = $true; break }
    Start-Sleep -Seconds 1
}
if (-not $listo) { Write-Host 'El emulador no respondio'; docker logs $docker; exit 1 }

. "$PSScriptRoot\entorno.ps1" -Carpeta $Carpeta

aws sns create-topic --name pedido-listo | Out-Null
Assert-Ok 'crear el topic'
$url = aws sqs create-queue --queue-name sms-enviados --query QueueUrl --output text
Assert-Ok 'crear la cola'

# Permiso para que SNS pueda escribir en la cola. Sin esto, el mensaje se pierde sin dar error.
$politica = @{
    Version   = '2012-10-17'
    Statement = @(@{
            Effect = 'Allow'; Principal = @{ Service = 'sns.amazonaws.com' }
            Action = 'sqs:SendMessage'; Resource = $cola
            Condition = @{ ArnEquals = @{ 'aws:SourceArn' = $topic } }
        })
} | ConvertTo-Json -Depth 6 -Compress
$archivo = [IO.Path]::GetTempFileName()
[IO.File]::WriteAllText($archivo, (@{ Policy = $politica } | ConvertTo-Json -Compress))
aws sqs set-queue-attributes --queue-url $url --attributes "file://$archivo"
Assert-Ok 'dar permiso a la cola'
Remove-Item $archivo

aws sns subscribe --topic-arn $topic --protocol sqs --notification-endpoint $cola | Out-Null
Assert-Ok 'suscribir la cola'
Write-Host 'Emulador listo. Topic: pedido-listo. Cola: sms-enviados.'
Write-Host 'Si Mensajeria ya estaba corriendo, reiniciala: cambiaron las credenciales y el certificado.'
