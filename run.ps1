# Test runner shortcut for PowerShell. Bash twin: ./run (keep both in sync).
#
#   .\run                                    interactive menu
#   .\run unit | api | ui | all              one layer (all = unit + api + ui on chrome; .\run all all = 3 browsers)
#   .\run ui firefox                         UI on chrome | firefox | edge | all (the 3 browsers)
#   .\run ui edge cart                       one feature: login | inventory | cart | checkout | special-users | browser-control | advanced-interaction | selenium-capabilities | accessibility | visual | users
#   .\run ui chrome "Should keep the cart"   one scenario by (the start of) its title
#   options: --show (watch the browser)  --label <name> (SESSION_LABEL)  --report (open the HTML report)
#   .\run api --mock                         API layer on the in-memory mock, no network (api layer only)
#   .\run ui chrome "Should keep the cart" --repeat 30   one scenario or feature N times, one at a time
#   .\run ui firefox --grid                  UI on the Selenium Grid of docker-compose.yml (Docker running); videos of failures in reports/videos
#   anything after -- goes straight to Maven: .\run ui -- -X
# Script blocked by the execution policy? powershell -ExecutionPolicy Bypass -File .\run.ps1 ...
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$FeaturesDir = 'src/test/resources/features'
$Browsers = @('chrome', 'firefox', 'edge')

function Stop-Run([string]$Message) { Write-Host "error: $Message" -ForegroundColor Red; exit 2 }

function Show-Usage {
    Get-Content -LiteralPath $PSCommandPath -TotalCount 13 |
        ForEach-Object { $_ -replace '^# ?', '' }
    exit 0
}

function Get-FeaturePath([string]$Name) {
    if ($Name -notmatch '^[A-Za-z0-9_-]+$') { return $null }
    foreach ($dir in 'ui', 'api') {
        $path = "$FeaturesDir/$dir/$Name.feature"
        if (Test-Path -LiteralPath $path) { return $path }
    }
    return $null
}

# Scenario titles as objects; an Outline title is cut before its first <placeholder>.
function Get-Scenarios([string]$Dir) {
    foreach ($file in Get-ChildItem -LiteralPath "$FeaturesDir/$Dir" -Filter '*.feature' | Sort-Object Name) {
        foreach ($line in Get-Content -LiteralPath $file.FullName -Encoding UTF8) {
            if ($line -match '^\s*Scenario( Outline)?:\s*(.+)$') {
                [pscustomobject]@{ Feature = $file.BaseName; Title = ($Matches[2] -replace '\s*<.*$', '') }
            }
        }
    }
}

# Title -> name filter: every character that is not a letter, digit or space becomes "." (any
# character), so quotes, % and parentheses never reach cmd.exe/mvnw.cmd. Cucumber matches it as a
# substring of the scenario name.
function Get-NameFilter([string]$Title) { return ($Title -replace '[^A-Za-z0-9 ]', '.') }

function Select-Option([string]$Prompt, [string[]]$Options) {
    Write-Host ''
    Write-Host $Prompt
    for ($i = 0; $i -lt $Options.Count; $i++) { Write-Host ('  {0,2}) {1}' -f ($i + 1), $Options[$i]) }
    while ($true) {
        $choice = Read-Host '>'
        $n = 0
        if ([int]::TryParse($choice, [ref]$n) -and $n -ge 1 -and $n -le $Options.Count) { return $Options[$n - 1] }
        Write-Host "  type a number from 1 to $($Options.Count)"
    }
}

# ---- arguments -------------------------------------------------------------------------------
$layer = ''; $browser = ''; $feature = ''; $scenario = ''; $show = $false; $label = ''; $report = $false; $mock = $false; $grid = $false; $repeat = ''
$extra = @()
$cliArgs = @($args)
for ($i = 0; $i -lt $cliArgs.Count; $i++) {
    $a = [string]$cliArgs[$i]
    switch -Regex ($a) {
        '^(-h|--help)$' { Show-Usage }
        '^--show$' { $show = $true; continue }
        '^--report$' { $report = $true; continue }
        '^--mock$' { $mock = $true; continue }
        '^--grid$' { $grid = $true; continue }
        '^--label$' {
            if ($i + 1 -ge $cliArgs.Count) { Stop-Run '--label needs a value' }
            $i++; $label = [string]$cliArgs[$i]; continue
        }
        '^--repeat$' {
            if ($i + 1 -ge $cliArgs.Count) { Stop-Run '--repeat needs a number' }
            $i++; $repeat = [string]$cliArgs[$i]; continue
        }
        '^--$' { $extra = @($cliArgs | Select-Object -Skip ($i + 1)); $i = $cliArgs.Count; continue }
        '^all$' { if ($layer) { $browser = 'all' } else { $layer = 'all' }; continue } # 2nd "all" = the 3 browsers
        '^(unit|api|ui)$' {
            if ($layer) { Stop-Run "two layers given: $layer and $a" }
            $layer = $a; continue
        }
        '^(chrome|firefox|edge)$' { $browser = $a; continue }
        default {
            if (Get-FeaturePath $a) { $feature = $a }
            elseif ($a.StartsWith('-')) { Stop-Run "unknown option $a (see .\run --help)" }
            else { $scenario = $a }
        }
    }
}

# ---- interactive menu ------------------------------------------------------------------------
if (-not $layer) {
    Write-Host 'Selenium suite runner - Ctrl+C to leave'
    switch -Wildcard (Select-Option 'What to run?' @(
            'UI scenarios', 'API scenarios', 'Unit tests (framework, no browser)',
            'Everything: unit + API + UI', 'Full regression: unit + API + UI on the 3 browsers')) {
        'UI*' { $layer = 'ui' }
        'API*' { $layer = 'api' }
        'Unit*' { $layer = 'unit' }
        'Everything*' { $layer = 'all' }
        'Full*' { $layer = 'all'; $browser = 'all' }
    }
    if ($layer -eq 'ui' -or ($layer -eq 'all' -and -not $browser)) {
        $browser = Select-Option 'Browser?' @('chrome', 'firefox', 'edge', 'all three')
        if ($browser -eq 'all three') { $browser = 'all' }
    }
    if ($layer -eq 'ui' -or $layer -eq 'api') {
        switch (Select-Option 'Scope?' @("All $layer scenarios", 'One feature', 'One scenario')) {
            'One feature' {
                $names = @(Get-ChildItem -LiteralPath "$FeaturesDir/$layer" -Filter '*.feature' | Sort-Object Name |
                        ForEach-Object { $_.BaseName })
                $feature = Select-Option 'Feature?' $names
            }
            'One scenario' {
                $rows = @(Get-Scenarios $layer)
                $chosen = Select-Option 'Scenario?' @($rows | ForEach-Object { "$($_.Feature) > $($_.Title)" })
                $scenario = $chosen.Substring($chosen.IndexOf(' > ') + 3)
            }
        }
    }
    if ($layer -eq 'api') {
        if ((Select-Option 'API target?' @('Real JSONPlaceholder', 'Mock (no network)')) -eq 'Mock (no network)') { $mock = $true }
    }
    if ($layer -eq 'ui' -or $layer -eq 'all') {
        if ((Select-Option 'Watch the browser?' @('No (headless)', 'Yes')) -eq 'Yes') { $show = $true }
    }
}

# ---- build the Maven runs --------------------------------------------------------------------
if (-not $layer) { Stop-Run 'nothing to run' }
if ($mock -and $layer -ne 'api') { Stop-Run '--mock applies to the API layer: .\run api --mock' }
if ($grid) {
    if ($layer -ne 'ui') { Stop-Run '--grid applies to the UI layer: .\run ui chrome --grid' }
    if ($show) { Stop-Run '--show opens a browser on this machine; on the Grid, watch the video in reports/videos (-- -Dvideo=all keeps every one)' }
    $dockerServer = try { docker version --format '{{.Server.Version}}' 2>$null } catch { $null }
    if (-not $dockerServer) { Stop-Run '--grid needs Docker running' }
}
if ($repeat) {
    if ($repeat -notmatch '^[1-9][0-9]*$') { Stop-Run "--repeat needs a positive number, got '$repeat'" }
    if ($layer -ne 'ui' -and $layer -ne 'api') { Stop-Run '--repeat applies to one ui or api scenario: .\run ui chrome "<title>" --repeat 30' }
    if (-not ($feature -or $scenario)) { Stop-Run '--repeat needs a scenario title or a feature (never the whole suite)' }
    if ($browser -eq 'all') { Stop-Run '--repeat runs on one browser: pick chrome, firefox or edge' }
}
if ($layer -eq 'unit' -and ($feature -or $scenario -or $browser)) { Write-Host 'note: unit tests ignore browser/feature/scenario' }
if ($layer -eq 'all' -and ($feature -or $scenario)) { Stop-Run 'a feature or scenario needs its layer: .\run ui|api <feature|title>' }
if ($feature) {
    $isApi = (Get-FeaturePath $feature) -like '*/api/*'
    if ($isApi -and $layer -ne 'api') { Stop-Run "'$feature' is an API feature: .\run api $feature" }
    if (-not $isApi -and $layer -ne 'ui') { Stop-Run "'$feature' is a UI feature: .\run ui $feature" }
}
if ($scenario) {
    # A title that matches nothing would run 0 scenarios and still pass: refuse it up front.
    $known = @(Get-Scenarios $(if ($layer -eq 'api') { 'api' } else { 'ui' }) |
            Where-Object { $_.Title -match (Get-NameFilter $scenario) })
    if ($known.Count -eq 0) { Stop-Run "no $layer scenario title contains '$scenario' (titles: .\run, then 'One scenario')" }
    Write-Host "matches $($known.Count) scenario title(s): $(($known | ForEach-Object { $_.Title }) -join ' | ')"
}
if (-not $browser) { $browser = 'chrome' }
$runBrowsers = if ($browser -eq 'all') { $Browsers } else { @($browser) }

$common = @('-B', '-ntp')
if ($feature) { $common += "-Dcucumber.features=$(Get-FeaturePath $feature)" }
if ($scenario) { $common += "-Dcucumber.filter.name=$(Get-NameFilter $scenario)" }
if ($show) { $common += '-Dheadless=false' }
# Headed on purpose: the Grid records its virtual screen, where a headless browser shows nothing.
if ($grid) { $common += '-Dgrid.url=http://localhost:4444', '-Dheadless=false' }

$steps = @()
if ($layer -eq 'unit' -or $layer -eq 'all') { $steps += [pscustomobject]@{ Desc = 'unit tests'; Profile = 'unit'; Browser = '' } }
if ($layer -eq 'api' -or $layer -eq 'all') { $steps += [pscustomobject]@{ Desc = $(if ($mock) { 'API scenarios (mock)' } else { 'API scenarios' }); Profile = 'api'; Browser = '' } }
if ($layer -eq 'ui' -or $layer -eq 'all') {
    foreach ($b in $runBrowsers) { $steps += [pscustomobject]@{ Desc = "UI scenarios on $b"; Profile = 'ui'; Browser = $b } }
}

# A terminal opened before the JDK was installed has no JAVA_HOME: read the value the installer
# saved for the machine/user, else look for a JDK 21 in the usual install folders.
function Resolve-Java {
    if ($env:JAVA_HOME -and (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))) { return }
    if (Get-Command java -ErrorAction SilentlyContinue) { return }
    $candidates = @(
        [Environment]::GetEnvironmentVariable('JAVA_HOME', 'Machine'),
        [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
    ) + @(Get-ChildItem -Path "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Java", "$env:ProgramFiles\Microsoft" `
            -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue | Sort-Object Name -Descending | ForEach-Object { $_.FullName })
    foreach ($jdk in $candidates) {
        if ($jdk -and (Test-Path -LiteralPath (Join-Path $jdk 'bin\java.exe'))) {
            $env:JAVA_HOME = $jdk.TrimEnd('\')
            Write-Host "using JAVA_HOME=$env:JAVA_HOME (this terminal was opened before Java was installed; a new one picks it up)"
            return
        }
    }
    Stop-Run 'Java 21 not found: install it (winget install EclipseAdoptium.Temurin.21.JDK) and open a new terminal'
}
Resolve-Java

# ---- run -------------------------------------------------------------------------------------
$ErrorActionPreference = 'Continue'
$results = @(); $failed = $false; $started = Get-Date
$repeatReport = 'target/cucumber/repeat-report.txt' # written by RepeatScenario
if (Test-Path -LiteralPath $repeatReport) { Remove-Item -LiteralPath $repeatReport }
$previousLabel = $env:SESSION_LABEL
foreach ($step in $steps) {
    $mvnArgs = if ($step.Profile -eq 'unit') { @('-B', '-ntp', '-Punit') } else { $common + "-P$($step.Profile)" }
    if ($step.Browser) { $mvnArgs += "-Dbrowser=$($step.Browser)" }
    if ($step.Profile -eq 'api' -and $mock) { $mvnArgs += '-Dmocks=true', '-Dapi.url=http://127.0.0.1:9' }
    if ($repeat) {
        # Same selection, run by the repetition harness (RepeatScenario) instead of the suite.
        if ($step.Profile -eq 'api') { $mvnArgs += '-Dcucumber.filter.tags=@api and not @wip' }
        $mvnArgs = @($mvnArgs | ForEach-Object { if ($_ -eq "-P$($step.Profile)") { '-Prepeat' } else { $_ } }) + "-Drepeat=$repeat"
    }
    $mvnArgs += $extra
    $stepLabel = $label
    if ($label -and $runBrowsers.Count -gt 1 -and $step.Browser) { $stepLabel = "$label-$($step.Browser)" }
    $env:SESSION_LABEL = if ($stepLabel) { $stepLabel } else { $previousLabel }

    Write-Host ''
    Write-Host "> $($step.Desc)" -ForegroundColor Cyan
    Write-Host ('  .\mvnw.cmd test ' + (($mvnArgs | ForEach-Object { if ($_ -match ' ') { "`"$_`"" } else { $_ } }) -join ' '))
    $t0 = Get-Date
    if ($grid) {
        New-Item -ItemType Directory -Force 'reports/videos' | Out-Null
        docker compose --profile $step.Browser up -d --wait
        if ($LASTEXITCODE -ne 0) { docker compose --profile $step.Browser down; Stop-Run 'the Selenium Grid did not start' }
    }
    & "$PSScriptRoot\mvnw.cmd" test @mvnArgs
    $code = $LASTEXITCODE
    if ($grid) { docker compose --profile $step.Browser down }
    $status = if ($code -eq 0) { 'passed' } else { $failed = $true; "FAILED (exit $code)" }
    $results += '{0,-28} {1,-18} {2,4}s' -f $step.Desc, $status, [int]((Get-Date) - $t0).TotalSeconds
}
$env:SESSION_LABEL = $previousLabel

Write-Host ''
Write-Host "-------- summary ($([int]((Get-Date) - $started).TotalSeconds)s)"
$results | ForEach-Object { Write-Host "  $_" -ForegroundColor $(if ($_ -match 'FAILED') { 'Red' } else { 'Green' }) }
if ($failed) { Write-Host "  failure details: reports/failures/$(if ($label) { $label } else { '<SESSION_LABEL>' })*/last-failure.log" }
$html = 'target/cucumber/report.html'
if ($repeat) { # first failed repetition, else the last one
    $html = if (Test-Path -LiteralPath $repeatReport) { (Get-Content -LiteralPath $repeatReport -Raw).Trim() } else { '' }
}
if ($repeat) { Write-Host ('  reports: target/cucumber/r01 .. r{0:d2}/report.html' -f [int]$repeat) }
elseif ($layer -ne 'unit') { Write-Host '  report: target/cucumber/report.html' }
if ($report -and $html -and (Test-Path -LiteralPath $html)) { Invoke-Item $html }
exit $(if ($failed) { 1 } else { 0 })
