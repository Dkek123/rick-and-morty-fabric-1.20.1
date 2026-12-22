$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$repoUrl = 'https://github.com/Dkek123/rick-and-morty-fabric-1.20.1.git'
$updateBranch = 'upgrade/v0.3.0'

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw 'Git не найден. Установи Git for Windows и повтори запуск.'
}

$tempRoot = Join-Path $env:TEMP ("rick-and-morty-push-" + [guid]::NewGuid().ToString('N'))
try {
    Write-Host 'Клонирую актуальный репозиторий...'
    git clone $repoUrl $tempRoot
    if ($LASTEXITCODE -ne 0) { throw 'Не удалось клонировать GitHub. Проверь интернет и доступ к репозиторию.' }

    Push-Location $tempRoot
    try {
        $baseBranch = git branch --show-current
        if ($null -eq $baseBranch) { $baseBranch = '' } else { $baseBranch = ([string]$baseBranch).Trim() }
        if (-not $baseBranch) {
            git checkout -B main
            $targetBranch = 'main'
        } else {
            git fetch origin ("+refs/heads/" + $updateBranch + ":refs/remotes/origin/" + $updateBranch) 2>$null
            if ($LASTEXITCODE -eq 0) {
                git checkout -B $updateBranch ("origin/" + $updateBranch)
            } else {
                git checkout -b $updateBranch
            }
            $targetBranch = $updateBranch
        }
        if ($LASTEXITCODE -ne 0) { throw 'Не удалось подготовить ветку для обновления.' }

        # Overlay the mod files on a fresh clone. Existing main stays untouched;
        # changes are pushed to a review branch when the remote is non-empty.
        $copyItems = Get-ChildItem -LiteralPath $projectRoot -Force |
            Where-Object { $_.Name -notin @('.git', '.gradle', 'build', 'out', 'run', '.idea') }
        foreach ($entry in $copyItems) {
            $destination = Join-Path $tempRoot $entry.Name
            if ($entry.PSIsContainer) {
                if (-not (Test-Path $destination)) { New-Item -ItemType Directory -Path $destination -Force | Out-Null }
                robocopy $entry.FullName $destination /E /R:2 /W:1 /XD .git .gradle build out run .idea /NFL /NDL /NJH /NJS /NP | Out-Null
                if ($LASTEXITCODE -ge 8) { throw "Не удалось скопировать папку $($entry.Name)." }
            } else {
                Copy-Item -LiteralPath $entry.FullName -Destination $destination -Force
            }
        }

        # Remove source files retired by v0.3.0 if they were present in earlier commits.
        @(
            'src/main/java/dev/dkk/rickmorty/entity/PortalCloudEntity.java',
            'src/main/java/dev/dkk/rickmorty/entity/FreezeProjectileEntity.java'
        ) | ForEach-Object {
            $retired = Join-Path $tempRoot $_
            if (Test-Path $retired) { Remove-Item -LiteralPath $retired -Force }
        }

        git add --all
        if ($LASTEXITCODE -ne 0) { throw 'Git не смог добавить файлы.' }
        $changes = git status --porcelain
        if ($LASTEXITCODE -ne 0) { throw 'Не удалось проверить Git status.' }
        if ($changes) {
            git commit -m 'Upgrade Rick and Morty Fabric mod to v0.3.0'
            if ($LASTEXITCODE -ne 0) { throw 'Коммит не создан. Проверь git user.name и git user.email.' }
        } else {
            Write-Host 'В удалённом репозитории уже находится эта версия проекта.'
        }

        git push --set-upstream origin $targetBranch
        if ($LASTEXITCODE -ne 0) { throw 'Push не прошёл. Проверь авторизацию GitHub и права на запись.' }
        if ($targetBranch -eq $updateBranch) {
            Write-Host "Готово: обновления отправлены в ветку $updateBranch. Открой GitHub и создай Pull Request в main после просмотра изменений."
        } else {
            Write-Host 'Репозиторий был пуст: проект отправлен в main. Проверь вкладку Actions.'
        }
    }
    finally {
        Pop-Location
    }
}
finally {
    if (Test-Path $tempRoot) { Remove-Item -LiteralPath $tempRoot -Recurse -Force }
}
