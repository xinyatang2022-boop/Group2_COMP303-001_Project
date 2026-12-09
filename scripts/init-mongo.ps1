
# COMP303-001 | Group 2
$ErrorActionPreference = "Stop"

Push-Location (Join-Path $PSScriptRoot "..")

try {
    docker compose up -d mongo

    if ($LASTEXITCODE -ne 0) {
        throw "Failed to start MongoDB."
    }

    Write-Host "Waiting for MongoDB..."

    $ready = $false

    for ($i = 0; $i -lt 30; $i++) {
        docker compose exec -T mongo mongosh --quiet --eval "db.adminCommand({ping:1}).ok" 2>$null

        if ($LASTEXITCODE -eq 0) {
            $ready = $true
            break
        }

        Start-Sleep -Seconds 2
    }

    if (-not $ready) {
        throw "MongoDB is not responding."
    }

    Write-Host "Checking replica set..."

    $js = "try { rs.status(); } catch(e) { if(e.code === 94) { rs.initiate({_id:'rs0',members:[{_id:0,host:'localhost:27017'}]}); } else { throw e; } }"

    docker compose exec -T mongo mongosh --quiet --eval $js

    if ($LASTEXITCODE -ne 0) {
        throw "Replica set initialization failed."
    }

    for ($i = 0; $i -lt 30; $i++) {
        $primary = docker compose exec -T mongo mongosh --quiet --eval "db.hello().isWritablePrimary"

        if ($LASTEXITCODE -eq 0 -and "$primary".Trim() -eq "true") {
            Write-Host "MongoDB replica set ready." -ForegroundColor Green
            return
        }

        Start-Sleep -Seconds 2
    }

    throw "MongoDB replica set is not ready."
}
finally {
    Pop-Location
}
