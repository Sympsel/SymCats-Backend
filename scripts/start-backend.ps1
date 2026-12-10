# The script automatically selects an installed JDK 25.
# It prompts for the MySQL username and password unless the matching
# SYMCATS_DB_USERNAME and SYMCATS_DB_PASSWORD environment variables are set.
# Run: .\scripts\start-backend.ps1
# Check only: .\scripts\start-backend.ps1 -CheckOnly

param(
    [string]$JdkHome,
    [switch]$CheckOnly
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot

function Test-Jdk25 {
    param([string]$Path)

    if ([string]::IsNullOrWhiteSpace($Path)) {
        return $false
    }

    $javaPath = Join-Path $Path "bin\java.exe"
    if (-not (Test-Path -LiteralPath $javaPath -PathType Leaf)) {
        return $false
    }

    $releasePath = Join-Path $Path "release"
    if (Test-Path -LiteralPath $releasePath -PathType Leaf) {
        $release = Get-Content -LiteralPath $releasePath -Raw
        if ($release -match 'JAVA_VERSION="25(?:\.|")') {
            return $true
        }
    }

    try {
        $versionText = (& $javaPath -version 2>&1 | Out-String)
        return $versionText -match 'version "25(?:\.|")'
    } catch {
        return $false
    }
}

function Resolve-Jdk25 {
    $candidates = [System.Collections.Generic.List[string]]::new()

    if (-not [string]::IsNullOrWhiteSpace($JdkHome)) {
        $candidates.Add($JdkHome)
    }
    if (-not [string]::IsNullOrWhiteSpace($env:SYMCATS_JAVA_HOME)) {
        $candidates.Add($env:SYMCATS_JAVA_HOME)
    }
    if (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
        $candidates.Add($env:JAVA_HOME)
    }

    $jdksRoot = Join-Path $HOME ".jdks"
    if (Test-Path -LiteralPath $jdksRoot -PathType Container) {
        Get-ChildItem -LiteralPath $jdksRoot -Directory |
            Sort-Object Name -Descending |
            ForEach-Object { $candidates.Add($_.FullName) }
    }

    $androidJbr = "D:\Software\Android\Android Studio\jbr"
    if (Test-Path -LiteralPath $androidJbr -PathType Container) {
        $candidates.Add($androidJbr)
    }

    foreach ($candidate in $candidates | Select-Object -Unique) {
        if (Test-Jdk25 $candidate) {
            return (Resolve-Path -LiteralPath $candidate).Path
        }
    }

    return $null
}

$resolvedJavaHome = Resolve-Jdk25
if ($null -eq $resolvedJavaHome) {
    throw "No JDK 25 installation was found. Set JAVA_HOME or SYMCATS_JAVA_HOME to a valid JDK 25 directory."
}

$env:JAVA_HOME = $resolvedJavaHome
Write-Host "Using JAVA_HOME=$resolvedJavaHome"

if ($CheckOnly) {
    exit 0
}

if ([string]::IsNullOrWhiteSpace($env:SYMCATS_DB_USERNAME)) {
    do {
        $env:SYMCATS_DB_USERNAME = (Read-Host "Enter MySQL username").Trim()
        if ([string]::IsNullOrWhiteSpace($env:SYMCATS_DB_USERNAME)) {
            Write-Host "MySQL username cannot be empty."
        }
    } while ([string]::IsNullOrWhiteSpace($env:SYMCATS_DB_USERNAME))
}

if ([string]::IsNullOrWhiteSpace($env:SYMCATS_DB_PASSWORD)) {
    $securePassword = Read-Host "Enter MySQL password for user '$env:SYMCATS_DB_USERNAME'" -AsSecureString
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    try {
        $env:SYMCATS_DB_PASSWORD =
            [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
}

Push-Location $projectRoot
try {
    & (Join-Path $projectRoot "gradlew.bat") bootRun --console=plain
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
