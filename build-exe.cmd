@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

echo [1/5] Verification jpackage...
where jpackage >nul 2>nul
if errorlevel 1 (
  echo ERREUR: jpackage introuvable. Utilisez un JDK 17+ dans le PATH.
  exit /b 1
)

echo [2/5] Build Maven + dependances runtime...
where mvn >nul 2>nul
if errorlevel 1 (
  echo ERREUR: mvn introuvable. Utilisez Maven 3.9+ dans le PATH.
  exit /b 1
)
mvn -q -DskipTests clean package dependency:copy-dependencies -DincludeScope=runtime
if errorlevel 1 (
  echo ERREUR: build Maven echoue.
  exit /b 1
)

set INPUT_DIR=target\package-input
if exist "%INPUT_DIR%" rmdir /s /q "%INPUT_DIR%"
mkdir "%INPUT_DIR%"

echo [3/5] Creation du jar lanceur...
echo Main-Class: com.example.camunda_engine.launcher.LocalEnvLauncher>target\manifest-launcher.mf
jar cfm "%INPUT_DIR%\camunda-launcher.jar" target\manifest-launcher.mf -C target\classes .
if errorlevel 1 (
  echo ERREUR: impossible de creer camunda-launcher.jar.
  exit /b 1
)

for %%F in (target\dependency\*.jar) do copy /y "%%F" "%INPUT_DIR%\" >nul

if not exist dist mkdir dist
if exist "dist\CamundaLocalEnv" rmdir /s /q "dist\CamundaLocalEnv"

echo [4/5] Generation de l executable Windows (app-image)...
jpackage --type app-image ^
  --name CamundaLocalEnv ^
  --input "%INPUT_DIR%" ^
  --main-jar camunda-launcher.jar ^
  --main-class com.example.camunda_engine.launcher.LocalEnvLauncher ^
  --dest dist ^
  --app-version 1.0.1
if errorlevel 1 (
  echo ERREUR: jpackage a echoue.
  exit /b 1
)

echo [5/5] Termine.
echo Executable: dist\CamundaLocalEnv\CamundaLocalEnv.exe

exit /b 0
