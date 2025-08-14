Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Chorus Cold Chain Reporting Test Runner" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Cleaning previous test results..." -ForegroundColor Yellow
if (Test-Path "target\surefire-reports") {
    Remove-Item "target\surefire-reports" -Recurse -Force
}
if (Test-Path "target\cucumber-report.html") {
    Remove-Item "target\cucumber-report.html" -Force
}
if (Test-Path "target\cucumber.json") {
    Remove-Item "target\cucumber.json" -Force
}

Write-Host ""
Write-Host "Starting tests..." -ForegroundColor Green
Write-Host ""

try {
    mvn clean test -Dtest=TestRunner -Dcucumber.options="--plugin pretty --plugin html:target/cucumber-report.html --plugin json:target/cucumber.json"
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Test execution completed!" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    
    if (Test-Path "target\cucumber-report.html") {
        Write-Host ""
        Write-Host "Opening test report..." -ForegroundColor Green
        Start-Process "target\cucumber-report.html"
    } else {
        Write-Host ""
        Write-Host "No test report generated. Check for errors above." -ForegroundColor Red
    }
    
} catch {
    Write-Host ""
    Write-Host "Error running tests: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Check the error details above." -ForegroundColor Red
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
