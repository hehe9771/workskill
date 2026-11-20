$ErrorActionPreference = 'Stop'
$logDir = 'D:\mydoc\workskill\doc\obsidian-update'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
$log = Join-Path $logDir 'fix-shortcuts.log'
Start-Transcript -Path $log -Force | Out-Null

$target = 'C:\Program1\Obsidian.exe'
$workdir = 'C:\Program1'
$links = @(
    'C:\ProgramData\Microsoft\Windows\Start Menu\Programs\Obsidian.lnk',
    'C:\Users\Public\Desktop\Obsidian.lnk'
)

foreach ($p in $links) {
    if (Test-Path $p) {
        $sh = New-Object -ComObject WScript.Shell
        $s = $sh.CreateShortcut($p)
        $s.TargetPath = $target
        $s.WorkingDirectory = $workdir
        $s.IconLocation = "$target,0"
        $s.Save()
        Write-Output "fixed: $p"
    } else {
        $dir = Split-Path $p -Parent
        New-Item -ItemType Directory -Force -Path $dir | Out-Null
        $sh = New-Object -ComObject WScript.Shell
        $s = $sh.CreateShortcut($p)
        $s.TargetPath = $target
        $s.WorkingDirectory = $workdir
        $s.IconLocation = "$target,0"
        $s.Save()
        Write-Output "created: $p"
    }
}

foreach ($p in $links) {
    $sh = New-Object -ComObject WScript.Shell
    $s = $sh.CreateShortcut($p)
    Write-Output "$p => $($s.TargetPath) | $($s.WorkingDirectory) | $($s.IconLocation)"
}

Stop-Transcript | Out-Null