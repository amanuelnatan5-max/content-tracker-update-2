$ErrorActionPreference = 'Stop'
$repo = 'amanuelnatan5-max/content-tracker-update-2'
$temp = $null

function Find-Gh {
    $cmd = Get-Command gh -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $paths = @(
        (Join-Path $env:ProgramFiles 'GitHub CLI\gh.exe'),
        (Join-Path $env:LOCALAPPDATA 'Programs\GitHub CLI\gh.exe')
    )
    foreach ($path in $paths) {
        if (Test-Path -LiteralPath $path) { return $path }
    }
    return $null
}

function Set-GhSecret {
    param([string]$GhPath, [string]$Name, [string]$Value)
    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = $GhPath
    $psi.Arguments = "secret set $Name --repo $repo"
    $psi.UseShellExecute = $false
    $psi.RedirectStandardInput = $true
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.CreateNoWindow = $true
    $process = [System.Diagnostics.Process]::Start($psi)
    $process.StandardInput.Write($Value)
    $process.StandardInput.Close()
    $stdout = $process.StandardOutput.ReadToEnd()
    $stderr = $process.StandardError.ReadToEnd()
    $process.WaitForExit()
    if ($process.ExitCode -ne 0) {
        throw "Could not save $Name. $stderr $stdout"
    }
    Write-Host "Saved GitHub Actions secret: $Name" -ForegroundColor Green
}

try {
    Write-Host ''
    Write-Host 'PROJECT CYPHER — SIGNED RELEASE SETUP' -ForegroundColor Cyan
    Write-Host 'Choose the private Project-Cypher-Release-Signing-Kit-v2.zip when the picker opens.'
    Write-Host 'The key and password will be sent directly to GitHub Secrets and will not be printed.'
    Write-Host ''

    Add-Type -AssemblyName System.Windows.Forms
    $picker = New-Object System.Windows.Forms.OpenFileDialog
    $picker.Title = 'Select Project-Cypher-Release-Signing-Kit-v2.zip'
    $picker.Filter = 'Signing kit ZIP (*.zip)|*.zip'
    $picker.Multiselect = $false
    if ($picker.ShowDialog() -ne [System.Windows.Forms.DialogResult]::OK) {
        throw 'No signing kit selected.'
    }
    $zipPath = $picker.FileName

    $gh = Find-Gh
    if (-not $gh) {
        $winget = Get-Command winget -ErrorAction SilentlyContinue
        if (-not $winget) {
            Start-Process 'https://cli.github.com/'
            throw 'Install the free GitHub CLI from the page opened, then run the CMD command again.'
        }
        Write-Host 'Installing the free GitHub CLI...' -ForegroundColor Cyan
        & $winget.Source install --id GitHub.cli --source winget --accept-package-agreements --accept-source-agreements
        if ($LASTEXITCODE -ne 0) { throw 'GitHub CLI installation failed. Install it free from https://cli.github.com/ and run the CMD command again.' }
        $env:Path += ';' + (Join-Path $env:ProgramFiles 'GitHub CLI')
        $gh = Find-Gh
        if (-not $gh) { throw 'GitHub CLI was installed. Close CMD, open a new CMD window, and run the same command again.' }
    }

    & $gh auth status --hostname github.com
    if ($LASTEXITCODE -ne 0) {
        Write-Host 'Complete the GitHub browser sign-in...' -ForegroundColor Yellow
        & $gh auth login --hostname github.com --web --git-protocol https
        if ($LASTEXITCODE -ne 0) { throw 'GitHub sign-in did not complete.' }
    }

    & $gh repo view $repo --json nameWithOwner
    if ($LASTEXITCODE -ne 0) { throw 'The signed-in GitHub account cannot access the Project Cypher repository.' }

    $temp = Join-Path $env:TEMP ('CypherReleaseKey-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Path $temp | Out-Null
    Expand-Archive -LiteralPath $zipPath -DestinationPath $temp
    $key = Get-ChildItem -LiteralPath $temp -Recurse -File -Filter 'project-cypher-release.jks' | Select-Object -First 1
    $passwordFile = Get-ChildItem -LiteralPath $temp -Recurse -File -Filter 'password.txt' | Select-Object -First 1
    if (-not $key -or -not $passwordFile) { throw 'This is not a valid Project Cypher release signing kit.' }

    $password = [IO.File]::ReadAllText($passwordFile.FullName).Trim()
    $base64 = [Convert]::ToBase64String([IO.File]::ReadAllBytes($key.FullName))
    if ([string]::IsNullOrWhiteSpace($password)) { throw 'The signing-kit password is empty.' }

    Write-Host 'Saving the private signing key and password to GitHub Actions Secrets...' -ForegroundColor Cyan
    Set-GhSecret $gh 'RELEASE_KEYSTORE_BASE64' $base64
    Set-GhSecret $gh 'RELEASE_KEYSTORE_PASSWORD' $password
    $password = $null
    $base64 = $null

    Write-Host 'Starting the signed Project Cypher release build...' -ForegroundColor Cyan
    & $gh workflow run build-apk.yml --repo $repo --ref main
    if ($LASTEXITCODE -ne 0) {
        throw 'The secrets were saved, but the release workflow did not start. Open GitHub Actions and run Build Project Cypher App manually.'
    }
    Write-Host ''
    Write-Host 'SUCCESS: signing secrets saved and signed release build started.' -ForegroundColor Green
    Start-Process "https://github.com/$repo/actions"
}
catch {
    Write-Host ''
    Write-Host ('SETUP STOPPED: ' + $_.Exception.Message) -ForegroundColor Red
    Write-Host 'If one secret was already saved, it remains saved. You can safely run the command again.'
}
finally {
    if ($temp -and (Test-Path -LiteralPath $temp)) {
        Remove-Item -LiteralPath $temp -Recurse -Force -ErrorAction SilentlyContinue
    }
}
Read-Host 'Press Enter to close'
