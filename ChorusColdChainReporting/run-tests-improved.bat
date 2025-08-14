@echo off
echo ========================================
echo Chorus Cold Chain Reporting Test Runner
echo ========================================
echo.

echo Cleaning previous test results...
if exist target\surefire-reports rmdir /s /q target\surefire-reports
if exist target\cucumber-report.html del target\cucumber-report.html
if exist target\cucumber.json del target\cucumber.json

echo.
echo Starting tests...
echo.

mvn clean test -Dtest=TestRunner -Dcucumber.options="--plugin pretty --plugin html:target/cucumber-report.html --plugin json:target/cucumber.json"

echo.
echo ========================================
echo Test execution completed!
echo ========================================

if exist target\cucumber-report.html (
    echo.
    echo Opening test report...
    start target\cucumber-report.html
) else (
    echo.
    echo No test report generated. Check for errors above.
)

echo.
echo Press any key to exit...
pause >nul
