param(
    [Parameter(Mandatory = $true)]
    [string]$BackupFile,
    [string]$ContainerName = "softwareprofile-postgres-prod",
    [string]$DbName = "software_portfolio",
    [string]$DbUser = "portfolio_user"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path -LiteralPath $BackupFile)) {
    throw "Backup file not found: $BackupFile"
}
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker CLI was not found in PATH."
}

$resolved = (Resolve-Path -LiteralPath $BackupFile).Path
$containerFile = "/tmp/restore-$(Get-Date -Format 'yyyyMMdd-HHmmss').dump"

try {
    Write-Host "[restore] Copying $resolved into container $ContainerName..."
    docker cp $resolved "${ContainerName}:${containerFile}"
    if ($LASTEXITCODE -ne 0) { throw "docker cp failed with exit code $LASTEXITCODE" }

    Write-Host "[restore] Restoring into database $DbName..."
    docker exec $ContainerName pg_restore -U $DbUser -d $DbName --clean --if-exists --no-owner --no-privileges $containerFile
    if ($LASTEXITCODE -ne 0) { throw "pg_restore failed with exit code $LASTEXITCODE" }

    Write-Host "[restore] Restore completed successfully."
}
finally {
    docker exec $ContainerName rm -f $containerFile 2>$null | Out-Null
}
