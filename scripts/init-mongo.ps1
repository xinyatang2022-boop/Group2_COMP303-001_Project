# COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
$ErrorActionPreference = "Stop"
docker compose up -d
if ($LASTEXITCODE -ne 0) { throw "Docker failed" }
for ($i=0; $i -lt 30; $i++) {
  docker compose exec -T mongo mongosh --quiet --eval 'db.adminCommand({ping:1}).ok' 2>$null
  if ($LASTEXITCODE -eq 0) { break }
  Start-Sleep -Seconds 2
}
docker compose exec -T mongo mongosh --quiet --eval 'try { rs.status() } catch(e) { rs.initiate({_id:"rs0",members:[{_id:0,host:"localhost:27017"}]}) }'
for ($i=0; $i -lt 30; $i++) {
  $primary = docker compose exec -T mongo mongosh --quiet --eval 'db.hello().isWritablePrimary'
  if ($primary -match '^true$') { Write-Host "MongoDB replica set ready"; exit 0 }
  Start-Sleep -Seconds 2
}
throw "MongoDB replica set is not ready"