param(
    [int[]]$RUN_INDICES = @(1, 2, 3),
    [int]$TOTAL_RUNS = 0
)

$JMETER_BIN = "C:\tools\apache-jmeter-5.6.3\bin\jmeter.bat"
$PROJECT_ROOT = Split-Path -Parent $PSScriptRoot

$JMX_FILE = Join-Path $PSScriptRoot "stress-test-filter.jmx"
$CSV_FILE = Join-Path $PSScriptRoot "test_data.csv"
$SEED_FILE = Join-Path $PROJECT_ROOT "energibridge\database\seed.sql"
$RESULTS_DIR = Join-Path $PROJECT_ROOT "sse-reports\improvements\jmeter\filter\stress_test"
$OUTPUT_PREFIX = "run_imp"
$MYSQL_CONTAINER = "mysql_webapp"
$WEBAPP_URL = "http://localhost:8080/MoneyArt-1.0-SNAPSHOT/"

if ($TOTAL_RUNS -le 0) {
    $TOTAL_RUNS = $RUN_INDICES.Count
}

# Posizionamento nella cartella dello script
Set-Location $PSScriptRoot

# Verifica preliminare dei file richiesti
if (-not (Test-Path -LiteralPath $JMETER_BIN)) {
    Write-Host "ERRORE: jmeter.bat non trovato in $JMETER_BIN" -ForegroundColor Red
    exit 1
}
if (-not (Test-Path -LiteralPath $SEED_FILE)) {
    Write-Host "ERRORE: seed.sql non trovato in $SEED_FILE" -ForegroundColor Red
    exit 1
}
if (-not (Test-Path -LiteralPath $JMX_FILE)) {
    Write-Host "ERRORE: $JMX_FILE non trovato" -ForegroundColor Red
    exit 1
}
if (-not (Test-Path -LiteralPath $CSV_FILE)) {
    Write-Host "NOTA: $CSV_FILE non trovato in $PSScriptRoot (verificare se il .jmx usa variabili o CSV)." -ForegroundColor Yellow
}

# Crea la cartella di destinazione se non esiste
New-Item -ItemType Directory -Force -Path "$RESULTS_DIR" | Out-Null

# Prepara lo script SQL in memoria sostituendo LOAD_FILE con un BLOB non nullo
$SEED_SQL = (Get-Content -LiteralPath $SEED_FILE -Raw) -replace "LOAD_FILE\('[^']+'\)", "UNHEX('89504E470D0A1A0A')"

foreach ($run in $RUN_INDICES) {
    $runTag = "${OUTPUT_PREFIX}_$run"
    Write-Host "==========================================================" -ForegroundColor Cyan
    Write-Host "=== RUN $run di $TOTAL_RUNS ($runTag) - STRESS TEST FILTER (IMPROVEMENTS) ===" -ForegroundColor Cyan
    Write-Host "==========================================================" -ForegroundColor Cyan

    # 1. Reset del DB tramite SQL preparato
    Write-Host "[1/4] Ripristino database su $MYSQL_CONTAINER da $SEED_FILE..." -ForegroundColor Gray
    $SEED_SQL | docker exec -i $MYSQL_CONTAINER mysql -uroot -proot moneyart 2>&1 | Where-Object {
        $_ -notmatch "Using a password on the command line interface can be insecure"
    }
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERRORE: Ripristino del database fallito alla Run $run ($runTag)! Interrompo." -ForegroundColor Red
        exit 1
    }

    # 2. Riavvio del container dell'application server (porta 8080) per azzerare pool, thread e sessioni
    $WEB_CONTAINER = docker ps --filter "publish=8080" --format "{{.Names}}" | Select-Object -First 1
    if ($WEB_CONTAINER) {
        Write-Host "[2/4] Riavvio container applicativo ($WEB_CONTAINER)..." -ForegroundColor Gray
        docker restart $WEB_CONTAINER | Out-Null
    } else {
        Write-Host "[2/4] Nessun container Docker trovato su porta 8080 (server locale), attendo pulizia thread..." -ForegroundColor Gray
        Start-Sleep -Seconds 15
    }

    # 3. Attesa attiva finché l'application server non torna pronto
    Write-Host "[3/4] Verifica disponibilità server su $WEBAPP_URL..." -ForegroundColor Gray
    $ready = $false
    for ($attempt = 1; $attempt -le 60; $attempt++) {
        try {
            $resp = Invoke-WebRequest -Uri $WEBAPP_URL -UseBasicParsing -TimeoutSec 3
            if ($resp.StatusCode -ge 200 -and $resp.StatusCode -lt 400) {
                $ready = $true
                break
            }
        } catch {
            Start-Sleep -Seconds 2
        }
    }
    if (-not $ready) {
        Write-Host "ERRORE: Il server non risponde su $WEBAPP_URL alla Run $run ($runTag)!" -ForegroundColor Red
        exit 1
    }
    Write-Host "Server pronto!" -ForegroundColor Green

    # Pulizia eventuali output precedenti per questa run
    $JTL_FILE = Join-Path $RESULTS_DIR "$runTag.jtl"
    $REPORT_DIR = Join-Path $RESULTS_DIR "report_$runTag"
    if (Test-Path -LiteralPath $JTL_FILE) { Remove-Item -LiteralPath $JTL_FILE -Force }
    if (Test-Path -LiteralPath $REPORT_DIR) { Remove-Item -Recurse -Force -LiteralPath $REPORT_DIR }

    # 4. Esecuzione JMeter
    Write-Host "[4/4] Avvio Run $run/$TOTAL_RUNS ($runTag) - JMeter Stress Test Filter (Improvements)..." -ForegroundColor Green
    & "$JMETER_BIN" -n -t "$JMX_FILE" -l "$JTL_FILE" -e -o "$REPORT_DIR"
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERRORE: JMeter terminato con codice $LASTEXITCODE alla Run $run ($runTag)!" -ForegroundColor Red
        exit 1
    }

    Write-Host "Run $run/$TOTAL_RUNS ($runTag) completata! Salvati: $JTL_FILE e $REPORT_DIR" -ForegroundColor Cyan
}

Write-Host "Esecuzione completata ($OUTPUT_PREFIX)! Output in: $RESULTS_DIR" -ForegroundColor Green