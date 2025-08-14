@echo off
echo Setting up JAVA_HOME permanently...
setx JAVA_HOME "C:\Program Files\Java\jdk-24" /M
echo JAVA_HOME has been set permanently to: C:\Program Files\Java\jdk-24
echo.
echo Running Cucumber tests...
call mvnw.cmd clean test
echo.
echo Tests completed! Check target/cucumber-report.html for detailed results.
pause 