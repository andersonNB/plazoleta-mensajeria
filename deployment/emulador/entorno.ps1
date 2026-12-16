# Apunta la AWS CLI al emulador, solo dentro del script que lo llama. Nunca usa tus credenciales reales.
param([string]$Carpeta = "$env:USERPROFILE\.aws\emulator")
$env:AWS_ENDPOINT_URL = 'https://127.0.0.1:9297'
$env:AWS_SHARED_CREDENTIALS_FILE = "$Carpeta\9297\emulator_credentials"
$env:AWS_CONFIG_FILE = "$Carpeta\9297\config"
$env:AWS_CA_BUNDLE = "$Carpeta\9297\ca.pem"
$env:AWS_REGION = 'us-east-1'
$env:AWS_DEFAULT_REGION = 'us-east-1'
$env:AWS_PAGER = ''
Remove-Item Env:AWS_ACCESS_KEY_ID, Env:AWS_SECRET_ACCESS_KEY, Env:AWS_SESSION_TOKEN, Env:AWS_PROFILE -ErrorAction SilentlyContinue
# Para que la AWS CLI y la consola muestren bien las tildes.
$env:PYTHONUTF8 = '1'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
