# Generates a BCrypt password hash and sys_user INSERT statement.
# Run: .\scripts\create-user.ps1 -Username user_name -Nickname "Display Name"

param(
    [Parameter(Mandatory)]
    [string]$Username,
    [Parameter(Mandatory)]
    [string]$Nickname,
    [string]$Phone,
    [string]$Email,
    [ValidateSet("USER", "ADMIN")]
    [string]$Role = "USER",
    [string]$JdkHome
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

$securePassword = Read-Host "Enter password for '$Username'" -AsSecureString
$passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
$environmentNames = @(
    "SYMCATS_USER_USERNAME",
    "SYMCATS_USER_NICKNAME",
    "SYMCATS_USER_PHONE",
    "SYMCATS_USER_EMAIL",
    "SYMCATS_USER_ROLE",
    "SYMCATS_USER_PASSWORD",
    "SYMCATS_USER_OUTPUT"
)
$previousEnvironment = @{}
foreach ($name in $environmentNames) {
    $previousEnvironment[$name] = [Environment]::GetEnvironmentVariable($name, "Process")
}

try {
    $env:SYMCATS_USER_USERNAME = $Username.Trim()
    $env:SYMCATS_USER_NICKNAME = $Nickname.Trim()
    $env:SYMCATS_USER_PHONE = $Phone
    $env:SYMCATS_USER_EMAIL = $Email
    $env:SYMCATS_USER_ROLE = $Role
    $env:SYMCATS_USER_PASSWORD =
        [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    $env:SYMCATS_USER_OUTPUT = "both"

    Push-Location $projectRoot
    try {
        & (Join-Path $projectRoot "gradlew.bat") `
            -q `
            generateUserSql `
            --console=plain
        exit $LASTEXITCODE
    } finally {
        Pop-Location
    }
} finally {
    foreach ($name in $environmentNames) {
        [Environment]::SetEnvironmentVariable(
            $name,
            $previousEnvironment[$name],
            "Process"
        )
    }
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
}
