@echo off
setlocal
where mvn >nul 2>nul
if %ERRORLEVEL% neq 0 (
  echo Maven is required. Install Maven or run the project through Maven-enabled IDE.
  exit /b 1
)
mvn %*
