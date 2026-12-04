param(
    [ValidateSet("once", "watch", "test")]
    [string]$Mode = "once"
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $ProjectRoot

$BuildDir = Join-Path $ProjectRoot "build"
$StagingDir = Join-Path ([System.IO.Path]::GetTempPath()) "pedulipangan_staging_$PID"
$IdeaOutDir = Join-Path $ProjectRoot "out\production\PeduliPangan"
$SqliteJar = "lib/sqlite-jdbc.jar"

function Stop-RunningPeduliPangan {
    param([System.Diagnostics.Process]$TrackedProcess = $null)

    if ($null -ne $TrackedProcess) {
        try {
            if (-not $TrackedProcess.HasExited) {
                Stop-Process -Id $TrackedProcess.Id -Force -ErrorAction SilentlyContinue
                $null = $TrackedProcess.WaitForExit(2000)
            }
        } catch {
        }
    }

    try {
        $procs = Get-CimInstance Win32_Process -Filter "Name = 'java.exe' OR Name = 'javaw.exe'" -ErrorAction SilentlyContinue
        if ($null -eq $procs) {
            $procs = Get-WmiObject Win32_Process -Filter "Name = 'java.exe' OR Name = 'javaw.exe'" -ErrorAction SilentlyContinue
        }
        foreach ($p in $procs) {
            if ($null -ne $p.CommandLine -and $p.CommandLine -like "*pedulipangan.Main*") {
                Stop-Process -Id $p.ProcessId -Force -ErrorAction SilentlyContinue
            }
        }
    } catch {
    }
}

function Invoke-CleanCompile {
    if (Test-Path -LiteralPath $StagingDir) {
        Remove-Item -LiteralPath $StagingDir -Recurse -Force -ErrorAction SilentlyContinue
    }
    $null = New-Item -ItemType Directory -Path $StagingDir -Force

    $javaFiles = @(Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object {
        $_.FullName.Substring($ProjectRoot.Length + 1)
    })

    if ($javaFiles.Count -eq 0) {
        Write-Host "[ERROR] Tidak ditemukan file .java di dalam folder src/." -ForegroundColor Red
        return $false
    }

    $ErrorActionPreference = "Continue"
    & javac -encoding UTF-8 -cp $SqliteJar -d $StagingDir $javaFiles
    $exitCode = $LASTEXITCODE
    $ErrorActionPreference = "Stop"

    if ($exitCode -ne 0) {
        if (Test-Path -LiteralPath $StagingDir) {
            Remove-Item -LiteralPath $StagingDir -Recurse -Force -ErrorAction SilentlyContinue
        }
        return $false
    }
    return $true
}

function Sync-BuildOutput {
    if (-not (Test-Path -LiteralPath $BuildDir)) {
        $null = New-Item -ItemType Directory -Path $BuildDir -Force
    }

    # Hapus file .class lama di build/ namun pertahankan file state preferensi UI & sesi dev
    Get-ChildItem -LiteralPath $BuildDir -Force -ErrorAction SilentlyContinue | Where-Object {
        $_.Name -ne ".dev_state.properties" -and $_.Name -ne ".ui_prefs.properties"
    } | Remove-Item -Recurse -Force -ErrorAction SilentlyContinue

    Copy-Item -Path (Join-Path $StagingDir "*") -Destination $BuildDir -Recurse -Force

    # Sinkronkan juga ke folder output IntelliJ IDEA jika tersedia
    if (Test-Path -LiteralPath $IdeaOutDir) {
        Get-ChildItem -LiteralPath $IdeaOutDir -Force -ErrorAction SilentlyContinue |
            Remove-Item -Recurse -Force -ErrorAction SilentlyContinue
        Copy-Item -Path (Join-Path $StagingDir "*") -Destination $IdeaOutDir -Recurse -Force
    }

    Remove-Item -LiteralPath $StagingDir -Recurse -Force -ErrorAction SilentlyContinue
}

function Get-SourceSnapshot {
    $map = @{}
    Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object {
        $rel = $_.FullName.Substring($ProjectRoot.Length + 1)
        $map[$rel] = "$($_.LastWriteTimeUtc.Ticks):$($_.Length)"
    }
    return $map
}

function Get-ChangedFiles {
    param($OldMap, $NewMap)
    $changed = New-Object System.Collections.Generic.List[string]
    foreach ($key in $NewMap.Keys) {
        if (-not $OldMap.ContainsKey($key) -or $OldMap[$key] -ne $NewMap[$key]) {
            $changed.Add((Split-Path -Leaf $key))
        }
    }
    foreach ($key in $OldMap.Keys) {
        if (-not $NewMap.ContainsKey($key)) {
            $changed.Add((Split-Path -Leaf $key))
        }
    }
    return $changed
}

if ($Mode -eq "once") {
    Write-Host "Mengompilasi kode sumber terbaru PeduliPangan..." -ForegroundColor Cyan
    if (-not (Invoke-CleanCompile)) {
        Write-Host "[GAGAL] Kompilasi gagal. Periksa pesan error di atas." -ForegroundColor Red
        exit 1
    }
    Stop-RunningPeduliPangan
    Sync-BuildOutput
    Write-Host "[OK] Kompilasi selesai dan jendela lama (jika ada) telah diperbarui." -ForegroundColor Green
    exit 0
}

if ($Mode -eq "test") {
    Write-Host "Mengompilasi dan menjalankan PengujianSistem..." -ForegroundColor Cyan
    if (-not (Invoke-CleanCompile)) {
        exit 1
    }
    Sync-BuildOutput
    & java -cp "build;$SqliteJar" pedulipangan.PengujianSistem
    exit $LASTEXITCODE
}

# Mode == "watch" (Live Auto-Reload saat update fitur / UI)
Write-Host "====================================================================" -ForegroundColor Green
Write-Host " PEDULIPANGAN - MODE LIVE RELOAD (AUTO-UPDATE UI & FITUR)" -ForegroundColor Green
Write-Host "====================================================================" -ForegroundColor Green
Write-Host " Memantau semua file .java di dalam folder src/..." -ForegroundColor Gray
Write-Host " Setiap kali Anda menyimpan perubahan kode / UI, aplikasi otomatis" -ForegroundColor Gray
Write-Host " dikompilasi ulang dan dimuat ulang pada menu yang sedang dibuka." -ForegroundColor Gray
Write-Host " Tekan Ctrl + C pada terminal ini untuk menghentikan Live Reload." -ForegroundColor Yellow
Write-Host "====================================================================" -ForegroundColor Green

$appProcess = $null

try {
    $ts = Get-Date -Format "HH:mm:ss"
    Write-Host "[$ts] Menyiapkan kompilasi awal..." -ForegroundColor Cyan
    if (-not (Invoke-CleanCompile)) {
        Write-Host "[$ts] [GAGAL KOMPILASI AWAL] Menunggu perbaikan file .java..." -ForegroundColor Red
    } else {
        Stop-RunningPeduliPangan
        Sync-BuildOutput
        $appProcess = Start-Process -FilePath "java" -ArgumentList @("-cp", "build;$SqliteJar", "pedulipangan.Main", "--dev") -NoNewWindow -PassThru
        Write-Host "[$ts] [AKTIF] Aplikasi berjalan (PID: $($appProcess.Id)). Silakan edit file .java untuk melihat update otomatis." -ForegroundColor Green
    }

    $snapshot = Get-SourceSnapshot

    while ($true) {
        Start-Sleep -Milliseconds 650
        $current = Get-SourceSnapshot
        $changedList = Get-ChangedFiles -OldMap $snapshot -NewMap $current

        if ($changedList.Count -gt 0) {
            # Debounce singkat agar penyimpanan multi-file selesai bersamaan
            while ($true) {
                Start-Sleep -Milliseconds 350
                $settle = Get-SourceSnapshot
                $moreChanges = Get-ChangedFiles -OldMap $current -NewMap $settle
                if ($moreChanges.Count -eq 0) {
                    $current = $settle
                    $changedList = Get-ChangedFiles -OldMap $snapshot -NewMap $current
                    break
                }
                $current = $settle
            }

            $snapshot = $current
            $names = ($changedList | Select-Object -Unique) -join ", "
            $ts = Get-Date -Format "HH:mm:ss"
            Write-Host ""
            Write-Host "[$ts] Perubahan terdeteksi ($names) -> Mengompilasi ulang..." -ForegroundColor Cyan

            if (Invoke-CleanCompile) {
                Stop-RunningPeduliPangan -TrackedProcess $appProcess
                Sync-BuildOutput

                $devFlag = "--dev-reload"
                if ($changedList -contains "LoginFrame.java") {
                    $devFlag = "--dev-login"
                }

                $appProcess = Start-Process -FilePath "java" -ArgumentList @("-cp", "build;$SqliteJar", "pedulipangan.Main", $devFlag) -NoNewWindow -PassThru
                $tsDone = Get-Date -Format "HH:mm:ss"
                Write-Host "[$tsDone] [BERHASIL] UI & fitur terbaru berhasil dimuat ulang! (PID: $($appProcess.Id))" -ForegroundColor Green
            } else {
                $tsErr = Get-Date -Format "HH:mm:ss"
                Write-Host "[$tsErr] [GAGAL KOMPILASI] Jendela aplikasi sebelumnya tetap dipertahankan. Silakan perbaiki kode..." -ForegroundColor Red
            }
        }
    }
} finally {
    Write-Host "`nMenghentikan sesi Live Reload PeduliPangan..." -ForegroundColor Yellow
    Stop-RunningPeduliPangan -TrackedProcess $appProcess
}
