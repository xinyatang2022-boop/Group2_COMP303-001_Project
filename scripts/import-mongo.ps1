
# COMP303-001 | Group 2
$ErrorActionPreference = "Stop"

Push-Location (Join-Path $PSScriptRoot "..")

try {
    $collections = @(
        "sellers",
        "products",
        "customers",
        "orders"
    )

    foreach ($collection in $collections) {
        $file = "sample-data/$collection.json"

        if (-not (Test-Path $file)) {
            throw "Missing sample data: $file"
        }
    }

    foreach ($collection in $collections) {
        $file = "sample-data/$collection.json"
        $containerFile = "/tmp/$collection.json"

        Write-Host "Importing $collection..."

        docker compose cp $file "mongo:$containerFile"

        if ($LASTEXITCODE -ne 0) {
            throw "Failed to copy $file"
        }

        docker compose exec -T mongo mongoimport `
            --db marketplace `
            --collection $collection `
            --file $containerFile `
            --jsonArray `
            --mode upsert `
            --upsertFields _id `
            --stopOnError

        if ($LASTEXITCODE -ne 0) {
            throw "Import failed: $collection"
        }

        docker compose exec -T mongo rm -f $containerFile

        Write-Host "$collection import command completed." -ForegroundColor Green
    }

    Write-Host "All import commands completed." -ForegroundColor Green
}
finally {
    Pop-Location
}
