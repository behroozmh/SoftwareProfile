<#
.SYNOPSIS
    Applies the realistic seed dataset to a PostgreSQL database running in a Docker container.
.DESCRIPTION
    Intended for the local/UAT application database (default: software_portfolio), not the automated
    test database. The SQL script is idempotent and uses fixed identifiers.
#>
[CmdletBinding()]
param(
    [string]$ContainerName = 'softwareprofile-postgres',
    [string]$DbName = 'software_portfolio',
    [string]$DbUser = 'portfolio_user',
    [string]$SqlFile = ''
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($SqlFile)) {
    $scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
    $SqlFile = Join-Path $scriptDir 'seed-real-data.sql'
}
if (-not (Test-Path -LiteralPath $SqlFile)) {
    throw "Seed SQL file not found: $SqlFile"
}

$containerSqlPath = '/tmp/seed-real-data.sql'
& docker cp $SqlFile "${ContainerName}:${containerSqlPath}"
if ($LASTEXITCODE -ne 0) {
    throw "docker cp failed for container $ContainerName"
}

try {
    & docker exec $ContainerName psql -v ON_ERROR_STOP=1 -U $DbUser -d $DbName -f $containerSqlPath
    if ($LASTEXITCODE -ne 0) {
        throw "psql seed failed for database $DbName"
    }
} finally {
    & docker exec $ContainerName rm -f $containerSqlPath | Out-Null
}

Write-Output "Seed dataset applied to $DbName in $ContainerName."
