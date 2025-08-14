# Set JAVA_HOME permanently
Write-Host "Setting up JAVA_HOME permanently..." -ForegroundColor Green
[Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Java\jdk-24", "Machine")
Write-Host "JAVA_HOME has been set permanently to: C:\Program Files\Java\jdk-24" -ForegroundColor Green

# Refresh environment variables in current session
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"

Write-Host "Running Cucumber tests..." -ForegroundColor Yellow
.\mvnw.cmd clean test

Write-Host "Tests completed! Check target/cucumber-report.html for detailed results." -ForegroundColor Green
Read-Host "Press Enter to continue" 