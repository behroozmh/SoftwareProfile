param(
    [string]$ContainerName = "softwareprofile-postgres-prod",
    [string]$DbName = "software_portfolio",
    [string]$DbUser = "portfolio_user",
    [string]$BackupDir = "",
    [int]$RetentionDays = 30
)

$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($BackupDir)) {
    $scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
    $BackupDir = Join-Path $scriptDir "..\..\backups"
}

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker CLI was not found in PATH."
}

New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$fileName = "${DbName}-${timestamp}.dump"
$hostFile = Join-Path $BackupDir $fileName
$containerFile = "/tmp/$fileName"

try {
    Write-Host "[backup] Dumping $DbName from container $ContainerName..."
    docker exec $ContainerName pg_dump -U $DbUser -d $DbName -Fc -Z 6 -f $containerFile
    if ($LASTEXITCODE -ne 0) { throw "pg_dump failed with exit code $LASTEXITCODE" }

    docker cp "${ContainerName}:${containerFile}" $hostFile
    if ($LASTEXITCODE -ne 0) { throw "docker cp failed with exit code $LASTEXITCODE" }

    $file = Get-Item $hostFile
    if ($file.Length -le 0) { throw "Backup file is empty: $hostFile" }
    Write-Host "[backup] Created $($file.FullName) ($($file.Length) bytes)"

    $cutoff = (Get-Date).AddDays(-$RetentionDays)
    Get-ChildItem -Path $BackupDir -Filter "${DbName}-*.dump" |
        Where-Object { $_.LastWriteTime -lt $cutoff } |
        ForEach-Object {
            Write-Host "[backup] Removing expired backup $($_.Name)"
            Remove-Item -Path $_.FullName -Force
        }
}
finally {
    docker exec $ContainerName rm -f $containerFile 2>$null | Out-Null
}
