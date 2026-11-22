param(
    [int]$Count = 100,
    [int]$DelayMs = 200,
    [int]$Port = 18888,
    [string]$LogFile = "deployment-traffic.log"
)

$ErrorActionPreference = "Stop"
$userBase64 = (kubectl get secret app-secret -n default -o 'jsonpath={.data.APP_USERNAME}').Trim()
$passBase64 = (kubectl get secret app-secret -n default -o 'jsonpath={.data.APP_PASSWORD}').Trim()
if (-not $userBase64 -or -not $passBase64) { throw "Missing credentials from app-secret" }
$username = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($userBase64))
$password = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($passBase64))
$encoded = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("${username}:${password}"))
$headers = @{ Authorization = "Basic $encoded" }
$uri = "http://localhost:$Port/api/tasks"

"# $(Get-Date -Format o) GET $uri; count=$Count; delayMs=$DelayMs" | Add-Content -Path $LogFile
for ($i = 1; $i -le $Count; $i++) {
    try {
        $r = Invoke-WebRequest -Uri $uri -Method Get -Headers $headers -UseBasicParsing -TimeoutSec 10
        $status = [int]$r.StatusCode
        $version = [string]$r.Headers['X-SRE-Version']
        if (-not $version) { $version = '(missing)' }
        $line = "$(Get-Date -Format HH:mm:ss.fff) | $i/$Count | HTTP $status | version=$version"
    }
    catch {
        $status = if ($_.Exception.Response -and $_.Exception.Response.StatusCode) { [int]$_.Exception.Response.StatusCode } else { 'ERR' }
        $line = "$(Get-Date -Format HH:mm:ss.fff) | $i/$Count | HTTP $status | version=? | $($_.Exception.Message)"
    }
    Write-Host $line
    $line | Add-Content -Path $LogFile
    if ($i -lt $Count -and $DelayMs -gt 0) { Start-Sleep -Milliseconds $DelayMs }
}
