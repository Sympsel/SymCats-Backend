# Drops and rebuilds the pet_adoption database, then imports schema.sql and data.sql.
# Stop the backend before running this script.
# Run: .\scripts\reset-database.ps1

param(
    [string]$MysqlExe,
    [string]$DbHost = $(if ($env:SYMCATS_DB_HOST) { $env:SYMCATS_DB_HOST } else { "localhost" }),
    [int]$Port = $(if ($env:SYMCATS_DB_PORT) { [int]$env:SYMCATS_DB_PORT } else { 3306 }),
    [switch]$Force
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$resetScript = Join-Path $projectRoot "src\main\resources\reset-schema.sql"
$schemaScript = Join-Path $projectRoot "src\main\resources\schema.sql"
$dataScript = Join-Path $projectRoot "src\main\resources\data.sql"

if (-not [string]::IsNullOrWhiteSpace($MysqlExe)) {
    $resolvedMysql = (Resolve-Path -LiteralPath $MysqlExe).Path
} elseif (-not [string]::IsNullOrWhiteSpace($env:SYMCATS_MYSQL_EXE)) {
    $resolvedMysql = (Resolve-Path -LiteralPath $env:SYMCATS_MYSQL_EXE).Path
} else {
    $mysqlCommand = Get-Command mysql -ErrorAction SilentlyContinue
    $commonMysqlPath = "D:\MySQL\MySQL Server 8.0\bin\mysql.exe"
    $resolvedMysql = if ($mysqlCommand) {
        $mysqlCommand.Source
    } elseif (Test-Path -LiteralPath $commonMysqlPath -PathType Leaf) {
        $commonMysqlPath
    } else {
        throw "mysql.exe was not found. Pass -MysqlExe or set SYMCATS_MYSQL_EXE."
    }
}

if (-not $Force) {
    Write-Host "This will DROP the pet_adoption database and rebuild it from schema.sql and data.sql."
    $confirmation = Read-Host "Type RESET to continue"
    if ($confirmation -cne "RESET") {
        throw "Database reset cancelled."
    }
}

$dbUsername = $env:SYMCATS_DB_USERNAME
if ([string]::IsNullOrWhiteSpace($dbUsername)) {
    do {
        $dbUsername = (Read-Host "Enter MySQL username").Trim()
    } while ([string]::IsNullOrWhiteSpace($dbUsername))
}

$hadPreviousMysqlPassword = Test-Path Env:MYSQL_PWD
$previousMysqlPassword = if ($hadPreviousMysqlPassword) {
    $env:MYSQL_PWD
} else {
    $null
}
$passwordPointer = [IntPtr]::Zero
if (-not $hadPreviousMysqlPassword) {
    $securePassword = Read-Host "Enter MySQL password for '$dbUsername'" -AsSecureString
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR(
        $securePassword
    )
}

function Invoke-MySqlScript {
    param(
        [string]$Path,
        [string]$Database
    )

    $arguments = @(
        "--host=$DbHost",
        "--port=$Port",
        "--user=$dbUsername",
        "--default-character-set=utf8mb4"
    )
    if (-not [string]::IsNullOrWhiteSpace($Database)) {
        $arguments += "--database=$Database"
    }

    Get-Content -LiteralPath $Path -Raw -Encoding UTF8 |
        & $resolvedMysql @arguments

    if ($LASTEXITCODE -ne 0) {
        throw "MySQL script failed with exit code $LASTEXITCODE`: $Path"
    }
}

try {
    if (-not $hadPreviousMysqlPassword) {
        $env:MYSQL_PWD =
            [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    }

    Invoke-MySqlScript $resetScript
    Invoke-MySqlScript $schemaScript
    Invoke-MySqlScript $dataScript "pet_adoption"

    & $resolvedMysql `
        "--host=$DbHost" `
        "--port=$Port" `
        "--user=$dbUsername" `
        "--default-character-set=utf8mb4" `
        "--database=pet_adoption" `
        "--execute=SELECT 'sys_user' AS table_name, COUNT(*) AS row_count FROM sys_user UNION ALL SELECT 'pet_category', COUNT(*) FROM pet_category UNION ALL SELECT 'pet', COUNT(*) FROM pet UNION ALL SELECT 'pet_image', COUNT(*) FROM pet_image UNION ALL SELECT 'adoption_application', COUNT(*) FROM adoption_application UNION ALL SELECT 'announcement', COUNT(*) FROM announcement UNION ALL SELECT 'consultation', COUNT(*) FROM consultation UNION ALL SELECT 'consultation_reply', COUNT(*) FROM consultation_reply;"

    if ($LASTEXITCODE -ne 0) {
        throw "Failed to verify rebuilt database."
    }
} finally {
    if ($hadPreviousMysqlPassword) {
        $env:MYSQL_PWD = $previousMysqlPassword
    } else {
        Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    }
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
}
