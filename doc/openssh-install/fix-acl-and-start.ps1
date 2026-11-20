$ErrorActionPreference = 'Continue'
$logDir = 'D:\mydoc\workskill\doc\openssh-install'
$log = Join-Path $logDir 'fix-acl-and-start.log'
Start-Transcript -Path $log -Force | Out-Null

function Show-Acl {
    param([string]$Path)
    Write-Output "### $Path"
    (Get-Acl $Path).Owner
    (Get-Acl $Path).AccessToString
}

Write-Output '=== before host key ACL ==='
foreach ($name in 'ssh_host_rsa_key', 'ssh_host_ecdsa_key', 'ssh_host_ed25519_key') {
    Show-Acl "C:\ProgramData\ssh\$name"
}
Write-Output '=== before logs ACL ==='
if (Test-Path 'C:\ProgramData\ssh\logs') { Show-Acl 'C:\ProgramData\ssh\logs' }

Write-Output '=== fix host key ACL ==='
foreach ($name in 'ssh_host_rsa_key', 'ssh_host_ecdsa_key', 'ssh_host_ed25519_key') {
    $p = "C:\ProgramData\ssh\$name"
    icacls.exe $p /setowner 'BUILTIN\Administrators' | Out-Null
    icacls.exe $p /inheritance:r | Out-Null
    icacls.exe $p /grant:r 'NT AUTHORITY\SYSTEM:F' 'BUILTIN\Administrators:F' | Out-Null
    icacls.exe $p /remove:g "$env:USERDOMAIN\$env:USERNAME" | Out-Null
    Write-Output "fixed $name (owner/ACL)"
}

Write-Output '=== fix logs ACL ==='
$logs = 'C:\ProgramData\ssh\logs'
if (Test-Path $logs) {
    icacls.exe $logs /setowner 'BUILTIN\Administrators' | Out-Null
    icacls.exe $logs /inheritance:r | Out-Null
    icacls.exe $logs /grant:r 'NT AUTHORITY\SYSTEM:(OI)(CI)F' 'BUILTIN\Administrators:(OI)(CI)F' | Out-Null
    Write-Output 'fixed logs dir'
} else {
    New-Item -ItemType Directory -Force -Path $logs | Out-Null
    icacls.exe $logs /inheritance:r | Out-Null
    icacls.exe $logs /grant:r 'NT AUTHORITY\SYSTEM:(OI)(CI)F' 'BUILTIN\Administrators:(OI)(CI)F' | Out-Null
    Write-Output 'created logs dir'
}

Write-Output '=== after host key ACL ==='
foreach ($name in 'ssh_host_rsa_key', 'ssh_host_ecdsa_key', 'ssh_host_ed25519_key') {
    Show-Acl "C:\ProgramData\ssh\$name"
}
Write-Output '=== after logs ACL ==='
Show-Acl $logs

Write-Output '=== restart sshd ==='
sc.exe stop sshd | Out-Null
Start-Sleep -Seconds 1
sc.exe start sshd
Start-Sleep -Seconds 3
sc.exe queryex sshd
Get-Service sshd | Format-Table Name, Status, StartType | Out-String | Write-Output

Write-Output '=== service events ==='
Get-WinEvent -FilterHashtable @{ LogName = 'System'; ProviderName = 'Service Control Manager' } -MaxEvents 50 -ErrorAction SilentlyContinue |
    Where-Object { $_.Message -match 'sshd|OpenSSH' } |
    Select-Object -First 8 TimeCreated, Id, LevelDisplayName, Message |
    Format-List

Write-Output '=== logs dir contents ==='
Get-ChildItem $logs -Force -ErrorAction SilentlyContinue | Format-Table Name, Length, LastWriteTime
Get-ChildItem $logs -File -ErrorAction SilentlyContinue | ForEach-Object {
    Write-Output "--- $($_.FullName) ---"
    Get-Content $_.FullName -Tail 60 -ErrorAction SilentlyContinue
}

Write-Output '=== port 22 ==='
Get-NetTCPConnection -LocalPort 22 -State Listen -ErrorAction SilentlyContinue | Format-Table LocalAddress, LocalPort, OwningProcess

Stop-Transcript | Out-Null