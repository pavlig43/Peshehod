$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    # The CLI keeps project volumes by default.
    supabase stop --project-id peshehod
    if ($LASTEXITCODE) { throw 'Supabase stop failed.' }
} finally {
    Pop-Location
}
