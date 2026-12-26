param(
    # Optional wireless debugging address from an already paired phone.
    [string] $Phone,
    [switch] $SkipAdb
)

$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $network = 'peshehod-local'
    $binding = 'com.docker.network.bridge.host_binding_ipv4'
    $networks = docker network ls --format '{{.Name}}'
    if ($LASTEXITCODE) { throw 'Start Docker Desktop with Linux containers.' }
    if ($networks -notcontains $network) {
        docker network create --driver bridge --opt "$binding=127.0.0.1" $network | Out-Null
        if ($LASTEXITCODE) { throw "Cannot create $network." }
    }
    $bridge = docker network inspect $network | ConvertFrom-Json
    if ($LASTEXITCODE -or $bridge.Driver -ne 'bridge' -or $bridge.Options.$binding -ne '127.0.0.1') {
        throw "Unsafe Docker network. Check $network before starting Supabase."
    }

    # Limit the Docker adapter to this CLI invocation; never change the user's PATH.
    $adapter = Join-Path $PSScriptRoot 'supabase\.temp\loopback'
    [void][IO.Directory]::CreateDirectory($adapter)
    & "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo "/out:$adapter\docker.exe" supabase\LoopbackDocker.cs
    if ($LASTEXITCODE) { throw 'Cannot build the loopback adapter.' }
    $originalPath = $env:PATH
    $originalDocker = $env:PESHEHOD_DOCKER
    try {
        $env:PESHEHOD_DOCKER = (Get-Command docker.exe).Source
        $env:PATH = "$adapter;$originalPath"
        # CLI output also contains server secrets.
        supabase start --network-id $network -o env | Out-Null
        if ($LASTEXITCODE) { throw 'Supabase start failed.' }
    } finally {
        $env:PATH = $originalPath
        $env:PESHEHOD_DOCKER = $originalDocker
    }
    # Check actual bindings, including a project that was already running.
    $ports = @(docker ps --filter 'label=com.supabase.cli.project=peshehod' --format '{{.Networks}} {{.Ports}}')
    if ($LASTEXITCODE -or !$ports -or ($ports -notmatch "^$network ") -or
        ($ports -match '(?<!127\.0\.0\.1):\d+->')) {
        supabase stop --project-id peshehod | Out-Null
        throw "Stopped Supabase. Check port bindings on $network."
    }
    foreach ($port in 54321..54324) {
        if (!($ports -match "127\.0\.0\.1:$port->")) {
            throw "Missing local port $port. Run stop-local.ps1 and start-local.ps1 again."
        }
    }
    Write-Host 'Verified Docker bindings: 127.0.0.1 only (54321-54324).'
    $key = supabase status -o env --override-name auth.publishable_key=LOCAL_KEY |
        ForEach-Object { if ($_ -cmatch '^LOCAL_KEY="?(sb_publishable_[A-Za-z0-9_-]+)"?$') { $Matches[1] } }
    if ($LASTEXITCODE -or !$key) { throw 'No publishable key in Supabase status.' }
    Set-Content -LiteralPath 'supabase/.temp/publishable-key' -Value $key -Encoding ascii -NoNewline
    Write-Host 'Studio  http://127.0.0.1:54323'
    Write-Host 'Mailpit http://127.0.0.1:54324'

    if ($SkipAdb) { return }
    $adb = (Get-Command adb -ErrorAction SilentlyContinue).Source
    if (!$adb) {
        $sdk = $env:ANDROID_HOME
        if (!$sdk) { $sdk = "$env:LOCALAPPDATA\Android\Sdk" }
        $adb = Join-Path $sdk 'platform-tools\adb.exe'
    }
    if ($Phone) {
        & $adb connect $Phone
        if ($LASTEXITCODE) { throw "Cannot connect to $Phone." }
    }
    $devices = @(& $adb devices)
    if ($LASTEXITCODE) { throw 'adb devices failed.' }
    $online = $devices -match '^\S+\s+device$'
    if (!$online) { Write-Warning 'No devices online. Rerun after connecting a device.' }
    foreach ($line in $online) {
        $serial = ($line -split '\s+')[0]
        & $adb -s $serial reverse tcp:54321 tcp:54321 | Out-Null
        if ($LASTEXITCODE) { throw "adb reverse failed for $serial." }
        Write-Host "$serial -> http://127.0.0.1:54321"
    }
} finally {
    Pop-Location
}
