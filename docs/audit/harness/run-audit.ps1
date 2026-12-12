param([Parameter(Mandatory = $true)][string]$Server)
# Runs the isolated audit server twice: phase 1 (tests + store items), phase 2 (verify after restart).
Set-Location $Server
Remove-Item -Force -ErrorAction SilentlyContinue world\session.lock, audit-done.txt
foreach ($n in 1, 2) {
    $p = Start-Process java -ArgumentList '-Xmx2G', '-jar', 'paper.jar', '--nogui' -RedirectStandardOutput "run$n.log" -RedirectStandardError "run$n.err" -NoNewWindow -PassThru
    if (-not $p.WaitForExit(300000)) { $p.Kill(); "phase $n TIMEOUT" }
    "phase $n finished"
}
Set-Content audit-done.txt 'done'
