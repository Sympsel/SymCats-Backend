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
. (Join-Path $PSScriptRoot "common.ps1")

$resolvedJavaHome = Resolve-SymCatsJdk25 -JdkHome $JdkHome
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
