# COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force sample-data | Out-Null
foreach ($collection in @("sellers", "products", "customers", "orders")) {
  $data = docker compose exec -T mongo mongoexport --db marketplace --collection $collection --jsonArray --quiet
  if ($LASTEXITCODE -ne 0) { throw "Export failed: $collection" }
  $data | Set-Content -Encoding utf8 "sample-data/$collection.json"
}
