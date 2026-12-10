# Creates a submission-safe source archive for the backend project.
# Run: .\scripts\export-source.ps1 -OutputPath ..\symcats-backend-code.zip

param(
    [string]$OutputPath = (Join-Path (Split-Path -Parent $PSScriptRoot) "symcats-backend-code.zip"),
    [switch]$Force
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$resolvedOutputPath = if ([IO.Path]::IsPathRooted($OutputPath)) {
    [IO.Path]::GetFullPath($OutputPath)
} else {
    [IO.Path]::GetFullPath((Join-Path (Get-Location) $OutputPath))
}

if (-not $resolvedOutputPath.EndsWith(".zip", [StringComparison]::OrdinalIgnoreCase)) {
    throw "OutputPath must end with .zip."
}
if ((Test-Path -LiteralPath $resolvedOutputPath) -and -not $Force) {
    throw "Output file already exists. Use -Force to overwrite: $resolvedOutputPath"
}

$outputDirectory = Split-Path -Parent $resolvedOutputPath
if (-not [string]::IsNullOrWhiteSpace($outputDirectory)) {
    [void](New-Item -ItemType Directory -Path $outputDirectory -Force)
}

$stagingRoot = Join-Path (
    [IO.Path]::GetTempPath()
) ("symcats-source-" + [Guid]::NewGuid().ToString("N"))

$rootFiles = @(
    ".gitattributes",
    ".gitignore",
    "build.gradle.kts",
    "gradle.properties",
    "gradlew",
    "gradlew.bat",
    "LICENSE",
    "README.md",
    "settings.gradle.kts"
)

$rootDirectories = @(
    "gradle",
    "scripts",
    "src"
)

try {
    [void](New-Item -ItemType Directory -Path $stagingRoot)

    foreach ($file in $rootFiles) {
        $source = Join-Path $projectRoot $file
        if (-not (Test-Path -LiteralPath $source -PathType Leaf)) {
            throw "Required root file is missing: $file"
        }
        Copy-Item -LiteralPath $source -Destination $stagingRoot
    }

    foreach ($directory in $rootDirectories) {
        $source = Join-Path $projectRoot $directory
        if (-not (Test-Path -LiteralPath $source -PathType Container)) {
            throw "Required source directory is missing: $directory"
        }
        Copy-Item -LiteralPath $source -Destination $stagingRoot -Recurse
    }

    $forbiddenRelativePaths = Get-ChildItem -LiteralPath $stagingRoot -Recurse -Force |
        ForEach-Object {
            [IO.Path]::GetRelativePath($stagingRoot, $_.FullName)
        } |
        Where-Object {
            $_ -match '(^|\\)(build|\.gradle|\.idea|\.kotlin|uploads|node_modules)(\\|$)' -or
            $_ -match '(^|\\)(local\.properties|[^\\]+\.iml)$' -or
            $_ -match '(^|\\)(\.DS_Store|Thumbs\.db|[^\\]+\.log)$'
        }

    if ($forbiddenRelativePaths) {
        throw "Forbidden paths were selected for packaging:`n$($forbiddenRelativePaths -join "`n")"
    }

    $archiveItems = Get-ChildItem -LiteralPath $stagingRoot -Force |
        Select-Object -ExpandProperty FullName
    Compress-Archive `
        -LiteralPath $archiveItems `
        -DestinationPath $resolvedOutputPath `
        -CompressionLevel Optimal `
        -Force

    Write-Host "Created source archive: $resolvedOutputPath"
} finally {
    if (Test-Path -LiteralPath $stagingRoot) {
        $resolvedStagingRoot = (Resolve-Path -LiteralPath $stagingRoot).Path
        $resolvedTempRoot = (Resolve-Path -LiteralPath ([IO.Path]::GetTempPath())).Path
        if (-not $resolvedStagingRoot.StartsWith(
                $resolvedTempRoot,
                [StringComparison]::OrdinalIgnoreCase
            )
        ) {
            throw "Refusing to remove a staging directory outside the system temp root."
        }
        Remove-Item -LiteralPath $resolvedStagingRoot -Recurse -Force
    }
}
