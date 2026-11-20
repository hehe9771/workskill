$ErrorActionPreference = 'Stop'
$logDir = 'D:\mydoc\workskill\doc\set-md-default'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd_HHmmss'
$log = Join-Path $logDir "set-md-default-$stamp.log"
Start-Transcript -Path $log -Force | Out-Null

$exe = 'C:\Program1\Obsidian.exe'
$progId = 'Obsidian.md'
$extKey = 'HKCU:\Software\Classes\.md'
$progKey = "HKCU:\Software\Classes\$progId"

Write-Output "=== backup existing .md FileExts ==="
$backup = Join-Path $logDir "md-fileexts-backup-$stamp.reg"
& reg.exe export 'HKCU\Software\Microsoft\Windows\CurrentVersion\Explorer\FileExts\.md' $backup /y | Out-Null
Write-Output "backup=$backup exists=$(Test-Path $backup)"

if (-not (Test-Path $exe)) {
    throw "Obsidian.exe not found: $exe"
}

Write-Output "=== create ProgID $progId ==="
New-Item -Path "$progKey\shell\open\command" -Force | Out-Null
New-Item -Path "$progKey\DefaultIcon" -Force | Out-Null
Set-Item -Path $progKey -Value 'Markdown Document'
New-ItemProperty -Path $progKey -Name 'FriendlyTypeName' -Value 'Markdown Document' -PropertyType String -Force | Out-Null
Set-Item -Path "$progKey\DefaultIcon" -Value "`"$exe`",0"
Set-Item -Path "$progKey\shell\open\command" -Value "`"$exe`" `"%1`""

Write-Output "=== create .md extension association ==="
New-Item -Path $extKey -Force | Out-Null
Set-Item -Path $extKey -Value $progId
New-ItemProperty -Path $extKey -Name 'Content Type' -Value 'text/markdown' -PropertyType String -Force | Out-Null
New-ItemProperty -Path $extKey -Name 'PerceivedType' -Value 'text' -PropertyType String -Force | Out-Null
New-Item -Path "$extKey\OpenWithProgids" -Force | Out-Null
$owp = [Microsoft.Win32.Registry]::CurrentUser.CreateSubKey('Software\Classes\.md\OpenWithProgids')
$owp.SetValue($progId, [byte[]](New-Object byte[] 0), [Microsoft.Win32.RegistryValueKind]::None)
$owp.Close()

Write-Output "=== add to Explorer OpenWithProgids ==="
$feKey = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Explorer\FileExts\.md\OpenWithProgids'
New-Item -Path $feKey -Force | Out-Null
$fe = [Microsoft.Win32.Registry]::CurrentUser.CreateSubKey('Software\Microsoft\Windows\CurrentVersion\Explorer\FileExts\.md\OpenWithProgids')
$fe.SetValue($progId, [byte[]](New-Object byte[] 0), [Microsoft.Win32.RegistryValueKind]::None)
$fe.Close()

Write-Output "=== register application capabilities ==="
$capKey = "$progKey\Capabilities"
New-Item -Path "$capKey\FileAssociations" -Force | Out-Null
New-ItemProperty -Path $capKey -Name 'ApplicationName' -Value 'Obsidian' -PropertyType String -Force | Out-Null
New-ItemProperty -Path "$capKey\FileAssociations" -Name '.md' -Value $progId -PropertyType String -Force | Out-Null
New-Item -Path 'HKCU:\Software\RegisteredApplications' -Force | Out-Null
New-ItemProperty -Path 'HKCU:\Software\RegisteredApplications' -Name 'Obsidian' -Value "Software\Classes\$progId\Capabilities" -PropertyType String -Force | Out-Null

Write-Output "=== notify shell ==="
Add-Type -TypeDefinition @"
using System;
using System.Runtime.InteropServices;
public static class ShellAssocNotify {
    [DllImport("shell32.dll", CharSet = CharSet.Auto, SetLastError = true)]
    public static extern void SHChangeNotify(int eventId, uint flags, IntPtr item1, IntPtr item2);
}
"@
[ShellAssocNotify]::SHChangeNotify(0x08000000, 0, [IntPtr]::Zero, [IntPtr]::Zero)

Write-Output "=== verify registry ==="
Get-ItemProperty $extKey | Format-List
Get-ItemProperty "$progKey\shell\open\command" | Format-List
Get-ItemProperty 'HKCU:\Software\RegisteredApplications' | Select-Object Obsidian | Format-List

Write-Output "=== verify assoc/ftype ==="
cmd /c "assoc .md" 2>&1
cmd /c "ftype $progId" 2>&1

Write-Output "=== verify effective handler via AssocQueryString ==="
Add-Type -TypeDefinition @"
using System;
using System.Text;
using System.Runtime.InteropServices;
public static class AssocQuery {
    [DllImport("Shlwapi.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    public static extern uint AssocQueryString(int flags, int str, string assoc, string extra, StringBuilder outBuf, ref uint outSize);
}
"@
$sb = New-Object System.Text.StringBuilder 1024
$size = [uint32]1024
$hr = [AssocQuery]::AssocQueryString(0, 2, '.md', $null, $sb, [ref]$size)
Write-Output "AssocQueryString hr=0x$('{0:X8}' -f $hr) exe=$($sb.ToString())"

Stop-Transcript | Out-Null