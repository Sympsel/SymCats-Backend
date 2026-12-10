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

function Resolve-SymCatsJdk25 {
    param([string]$JdkHome)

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

    $knownJbrPaths = @(
        "D:\Software\Android\Android Studio\jbr",
        "D:\Software\JB\IntelliJ IDEA 2026.2.2\jbr"
    )
    foreach ($path in $knownJbrPaths) {
        if (Test-Path -LiteralPath $path -PathType Container) {
            $candidates.Add($path)
        }
    }

    foreach ($candidate in $candidates | Select-Object -Unique) {
        if (Test-Jdk25 $candidate) {
            return (Resolve-Path -LiteralPath $candidate).Path
        }
    }

    return $null
}
