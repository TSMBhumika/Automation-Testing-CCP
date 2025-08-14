@echo off
echo Running Cucumber tests...
set JAVA_HOME=C:\Program Files\Java\jdk-24
call mvnw.cmd clean test
echo.
echo Tests completed! Check target/cucumber-report.html for detailed results.
pause 