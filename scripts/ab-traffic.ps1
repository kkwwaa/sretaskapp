param(
    [ValidateSet("control", "beta", "other")]
    [string]$Group = "control",
    [int]$Count = 400,
    [int]$DelayMs = 150,
    [int]$Port = 18888,
    [string]$LogFile = ""
)

$ErrorActionPreference = "Stop"
if (-not $LogFile) { $LogFile = "ab-$Group.log" }
$user64 = (kubectl get secret app-secret -n default -o 'jsonpath={.data.APP_USERNAME}').Trim()
$pass64 = (kubectl get secret app-secret -n default -o 'jsonpath={.data.APP_PASSWORD}').Trim()
if (-not $user64 -or -not $pass64) { throw "app-secret credentials missing" }
$username = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($user64))
$password = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($pass64))
$auth = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("${username}:${password}"))
$headers = @{ Authorization = "Basic $auth" }
if ($Group -ne "control") { $headers['X-User-Group'] = $Group }
$uri = "http://localhost:$Port/api/tasks"
"# $(Get-Date -Format o) group=$Group GET $uri count=$Count delayMs=$DelayMs" | Add-Content -Path $LogFile
for ($i = 1; $i -le $Count; $i++) {
    try {
        $res = Invoke-WebRequest -Uri $uri -Method GET -Headers $headers -UseBasicParsing -TimeoutSec 10
        $status = [int]$res.StatusCode
        $version = [string]$res.Headers['X-SRE-Version']
        if (-not $version) { $version = "missing" }
        $line = "$(Get-Date -Format HH:mm:ss.fff) | group=$Group | $i/$Count | HTTP $status | version=$version"
    }
    catch {
        $status = if ($_.Exception.Response -and $_.Exception.Response.StatusCode) { [int]$_.Exception.Response.StatusCode } else { 'ERR' }
        $line = "$(Get-Date -Format HH:mm:ss.fff) | group=$Group | $i/$Count | HTTP $status | version=? | $($_.Exception.Message)"
    }
    Write-Host $line
    $line | Add-Content -Path $LogFile
    if ($i -lt $Count -and $DelayMs -gt 0) { Start-Sleep -Milliseconds $DelayMs }
}
