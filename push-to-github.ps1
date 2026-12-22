$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw 'Git не найден. Установи Git for Windows и повтори запуск.'
}
if (-not (Test-Path '.git')) {
    git init -b main
}
git add .
if (-not (git status --porcelain)) {
    Write-Host 'Нет изменений для коммита.'
} else {
    git commit -m 'Initial Rick and Morty Fabric 1.20.1 mod'
}
if (-not (git remote get-url origin 2>$null)) {
    git remote add origin 'https://github.com/Dkek123/rick-and-morty-fabric-1.20.1.git'
}
git push -u origin main
