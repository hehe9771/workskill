$ErrorActionPreference = 'Continue'
$logDir = 'D:\mydoc\workskill\doc\openssh-install'
$log = Join-Path $logDir 'diagnose.log'
Start-Transcript -Path $log -Force | Out-Null

Write-Output '=== sc qc sshd ==='
sc.exe qc sshd

Write-Output '=== sc start sshd ==='
sc.exe start sshd
Write-Output "sc exit=$LASTEXITCODE"
Start-Sleep -Seconds 2

Write-Output '=== Get-Service ==='
Get-Service sshd | Format-List Name, Status, StartType

Write-Output '=== Service Control Manager events ==='
try {
    Get-WinEvent -FilterHashtable @{ LogName = 'System'; ProviderName = 'Service Control Manager' } -MaxEvents 50 -ErrorAction Stop |
        Where-Object { $_.Message -match 'sshd|OpenSSH' } |
        Select-Object -First 10 TimeCreated, Id, LevelDisplayName, Message |
        Format-List
} catch {
    Write-Output "event query failed: $($_.Exception.Message)"
}

Write-Output '=== OpenSSH logs ==='
Get-WinEvent -ListLog '*OpenSSH*' -ErrorAction SilentlyContinue | Format-Table LogName, IsEnabled, RecordCount

Write-Output '=== Application events mentioning sshd ==='
try {
    Get-WinEvent -LogName Application -MaxEvents 100 -ErrorAction Stop |
        Where-Object { $_.ProviderName -match 'ssh|OpenSSH' -or $_.Message -match 'sshd' } |
        Select-Object -First 10 TimeCreated, ProviderName, Id, Message |
        Format-List
} catch {
    Write-Output "application event query failed: $($_.Exception.Message)"
}

Write-Output '=== sshd -T ==='
Push-Location 'C:\Windows\System32\OpenSSH'
& .\sshd.exe -T 2>&1 | Out-String | Write-Output
Write-Output "sshd -T exit=$LASTEXITCODE"
Pop-Location

Write-Output '=== ProgramData ssh files ==='
Get-ChildItem 'C:\ProgramData\ssh' -Force | Format-Table Name, Length, LastWriteTime
Write-Output '=== ProgramData ssh ACL ==='
icacls.exe 'C:\ProgramData\ssh'
Write-Output '=== host key ACL ==='
icacls.exe 'C:\ProgramData\ssh\ssh_host_ed25519_key'

Write-Output '=== port 22 ==='
Get-NetTCPConnection -LocalPort 22 -ErrorAction SilentlyContinue | Format-Table LocalAddress, LocalPort, State, OwningProcess
Write-Output '=== excluded port ranges ==='
netsh interface ipv4 show excludedportrange protocol=tcp

Write-Output '=== sshd -d (3s) ==='
$out = Join-Path $logDir 'sshd-debug.out'
$err = Join-Path $logDir 'sshd-debug.err'
Remove-Item $out, $err -Force -ErrorAction SilentlyContinue
$p = Start-Process -FilePath 'C:\Windows\System32\OpenSSH\sshd.exe' -ArgumentList '-d' -RedirectStandardOutput $out -RedirectStandardError $err -PassThru
Start-Sleep -Seconds 3
if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force }
Write-Output '--- debug stdout ---'
Get-Content $out -ErrorAction SilentlyContinue
Write-Output '--- debug stderr ---'
Get-Content $err -ErrorAction SilentlyContinue

Stop-Transcript | Out-Null