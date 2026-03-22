@echo off
setlocal
set "MVN=C:\Users\deeks\AppData\Local\Temp\chocolatey\ChocolateyScratch\maven\3.9.14\apache-maven-3.9.14\bin\mvn.cmd"
call "%MVN%" spring-boot:run
