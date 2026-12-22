<#
.SYNOPSIS
    Loads JDK 17 and Maven into the current PowerShell session for local development.
.EXAMPLE
    . .\scripts\dev-env.ps1
#>
[CmdletBinding()]
param(
    [string]$JavaHome,
    [string]$MavenHome
)

if (-not $JavaHome) {
    $javaPatterns = @(
        'D:\apps\java\jdk-17*',
        'D:\app\java\jdk-17*',
        'C:\Program Files\Java\jdk-17*',
        'C:\Program Files\Eclipse Adoptium\jdk-17*',
        'C:\Program Files\Microsoft\jdk-17*'
    )
    foreach ($pattern in $javaPatterns) {
        $candidate = Get-ChildItem -Path $pattern -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($candidate) {
            $JavaHome = $candidate.FullName
            break
        }
    }
}
if (-not $JavaHome -and $env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $javaVersionOutput = & (Join-Path $env:JAVA_HOME 'bin\java.exe') -version 2>&1 | Out-String
    if ($javaVersionOutput -match 'version "17\.') {
        $JavaHome = $env:JAVA_HOME
    }
}
if (-not $JavaHome) {
    throw 'JDK 17 not found. Set JAVA_HOME to a JDK 17 installation or pass -JavaHome.'
}

if (-not $MavenHome) {
    $mavenCandidates = @(
        'D:\apps\apache-maven',
        'D:\app\apache-maven',
        'C:\Program Files\Apache\maven',
        'C:\Program Files\Apache\apache-maven',
        'C:\apache-maven'
    )
    foreach ($candidate in $mavenCandidates) {
        if (Test-Path (Join-Path $candidate 'bin\mvn.cmd')) {
            $MavenHome = $candidate
            break
        }
    }
}
if (-not $MavenHome) {
    throw 'Maven not found. Pass -MavenHome pointing to the Maven installation directory.'
}

$env:JAVA_HOME = $JavaHome
$env:MAVEN_HOME = $MavenHome
$env:Path = "$JavaHome\bin;$MavenHome\bin;$env:Path"

Write-Output "JAVA_HOME=$env:JAVA_HOME"
Write-Output "MAVEN_HOME=$env:MAVEN_HOME"
& cmd /c "`"$JavaHome\bin\java.exe`" -version 2>&1"
& "$MavenHome\bin\mvn.cmd" -version | Select-Object -First 3
