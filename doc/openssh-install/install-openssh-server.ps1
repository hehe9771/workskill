$ErrorActionPreference = 'Stop'
$logDir = 'D:\mydoc\workskill\doc\openssh-install'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
$log = Join-Path $logDir 'elevated-install.log'
Start-Transcript -Path $log -Force | Out-Null
$failed = $false

function Set-StrictKeyAcl {
    param([string]$Path)
    & icacls.exe $Path /inheritance:r /grant:r 'SYSTEM:F' 'Administrators:F' | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "icacls failed for $Path (exit $LASTEXITCODE)"
    }
}

try {
    Write-Output 'STEP capability check'
    $caps = Get-WindowsCapability -Online -Name 'OpenSSH.Server*'
    $caps | Format-Table Name, State | Out-String | Write-Output
    $cap = $caps | Where-Object { $_.Name -like 'OpenSSH.Server*' } | Select-Object -First 1
    if ($cap -and $cap.State -ne 'Installed') {
        Write-Output "STEP add capability $($cap.Name)"
        try {
            Add-WindowsCapability -Online -Name $cap.Name | Format-Table | Out-String | Write-Output
        } catch {
            Write-Output "WARN Add-WindowsCapability failed: $($_.Exception.Message)"
        }
    }

    Write-Output 'STEP ensure sshd_config'
    $sshDir = 'C:\ProgramData\ssh'
    New-Item -ItemType Directory -Force -Path $sshDir | Out-Null
    $cfg = Join-Path $sshDir 'sshd_config'
    if (-not (Test-Path $cfg)) {
        Copy-Item 'C:\Windows\System32\OpenSSH\sshd_config_default' $cfg -Force
        Write-Output 'Copied sshd_config_default to sshd_config'
    } else {
        Write-Output 'sshd_config already exists'
    }

    Write-Output 'STEP host keys'
    $keygen = 'C:\Windows\System32\OpenSSH\ssh-keygen.exe'
    $keys = @(
        @{ Type = 'rsa'; Bits = '4096'; File = 'ssh_host_rsa_key' },
        @{ Type = 'ecdsa'; Bits = $null; File = 'ssh_host_ecdsa_key' },
        @{ Type = 'ed25519'; Bits = $null; File = 'ssh_host_ed25519_key' }
    )
    foreach ($k in $keys) {
        $keyPath = Join-Path $sshDir $k.File
        if (-not (Test-Path $keyPath)) {
            if ($k.Bits) {
                & $keygen -q -t $k.Type -b $k.Bits -f $keyPath -N '""'
            } else {
                & $keygen -q -t $k.Type -f $keyPath -N '""'
            }
            if ($LASTEXITCODE -ne 0) {
                throw "ssh-keygen failed for $($k.File) (exit $LASTEXITCODE)"
            }
            Set-StrictKeyAcl -Path $keyPath
            Write-Output "Generated $($k.File)"
        } else {
            Set-StrictKeyAcl -Path $keyPath
            Write-Output "Host key exists: $($k.File)"
        }
    }

    Write-Output 'STEP set service startup type'
    Set-Service -Name sshd -StartupType Automatic

    Write-Output 'STEP start sshd'
    Start-Service sshd
    Start-Sleep -Seconds 2
    $svc = Get-Service sshd
    $svc | Format-Table Name, Status, StartType | Out-String | Write-Output
    if ($svc.Status -ne 'Running') {
        throw "sshd service is not running: $($svc.Status)"
    }

    Write-Output 'STEP firewall rule'
    $fw = Get-NetFirewallRule -Name 'OpenSSH-Server-In-TCP' -ErrorAction SilentlyContinue
    if (-not $fw) {
        New-NetFirewallRule -Name 'OpenSSH-Server-In-TCP' -DisplayName 'OpenSSH Server (sshd)' -Enabled True -Direction Inbound -Protocol TCP -Action Allow -LocalPort 22 | Out-Null
        Write-Output 'Created firewall rule OpenSSH-Server-In-TCP'
    } else {
        Write-Output "Firewall rule exists: Enabled=$($fw.Enabled)"
    }

    Write-Output 'STEP sshd -T config test'
    Push-Location 'C:\Windows\System32\OpenSSH'
    try {
        $configText = & .\sshd.exe -T 2>&1 | Out-String
    } finally {
        Pop-Location
    }
    Write-Output $configText
    if ($LASTEXITCODE -ne 0) {
        throw "sshd -T failed with exit $LASTEXITCODE"
    }

    Write-Output 'STEP listen check'
    Start-Sleep -Seconds 1
    $listen = Get-NetTCPConnection -LocalPort 22 -State Listen -ErrorAction SilentlyContinue
    $listen | Format-Table LocalAddress, LocalPort, OwningProcess | Out-String | Write-Output
    if (-not $listen) {
        throw 'sshd is running but nothing is listening on port 22'
    }

    Write-Output 'OK OpenSSH Server configured and running'
} catch {
    $failed = $true
    Write-Output "ERROR: $($_.Exception.Message)"
    Write-Output $_.ScriptStackTrace
} finally {
    Stop-Transcript | Out-Null
}

if ($failed) { exit 1 } else { exit 0 }