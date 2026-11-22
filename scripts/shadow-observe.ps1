param(
    [int]$Samples = 50,
    [int]$IntervalSec = 5,
    [string]$BaseUrl = "http://localhost:8428",
    [string]$LogFile = "shadow-metrics.log"
)
$ErrorActionPreference = "Stop"
$query = 'sum by (version) (http_server_requests_seconds_count{app="sre-rollout-lab",uri="/api/tasks",method="GET",version=~"v1|v2"})'
$encoded = [uri]::EscapeDataString($query)
$uri = "$BaseUrl/api/v1/query?query=$encoded"
"# $(Get-Date -Format o) samples=$Samples interval=$IntervalSec query=$query" | Add-Content -Path $LogFile
for ($i = 1; $i -le $Samples; $i++) {
    try {
        $response = Invoke-RestMethod -Uri $uri -Method Get -TimeoutSec 12
        if ($response.status -ne 'success') { throw "VictoriaMetrics API status=$($response.status)" }
        $counts = @{ v1 = 0.0; v2 = 0.0 }
        foreach ($item in $response.data.result) {
            $v = [string]$item.metric.version
            if ($counts.ContainsKey($v)) {
                $counts[$v] += [double]::Parse([string]$item.value[1], [Globalization.CultureInfo]::InvariantCulture)
            }
        }
        $line = '{0} | {1}/{2} | v1_count={3:F0} | v2_count={4:F0}' -f (Get-Date -Format 'HH:mm:ss.fff'), $i, $Samples, $counts.v1, $counts.v2
    } catch {
        $line = "$(Get-Date -Format HH:mm:ss.fff) | $i/$Samples | ERROR=$($_.Exception.Message)"
    }
    Write-Host $line
    $line | Add-Content -Path $LogFile
    if ($i -lt $Samples) { Start-Sleep -Seconds $IntervalSec }
}
