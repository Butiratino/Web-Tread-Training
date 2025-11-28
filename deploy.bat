@echo off
chcp 65001 >nul
setlocal

:: === НАСТРОЙ ЭТИ ПУТИ ПОД СЕБЯ ===
set TOMCAT_HOME=C:\Program Files\Apache Software Foundation\Tomcat 9.0
set TOMCAT_SERVICE_NAME=Tomcat9
set PROJECT_DIR=%~dp0
set WAR_FILE=%PROJECT_DIR%target\thread-trainer.war
set WEBAPPS_DIR=%TOMCAT_HOME%\webapps

:: === Проверка наличия .war-файла ===
if not exist "%WAR_FILE%" (
    echo Ошибка: не найден файл %WAR_FILE%
    echo Сначала выполните: mvn clean package
    pause
    exit /b 1
)

:: === Остановка Tomcat ===
echo Останавливаем службу Tomcat...
net stop "%TOMCAT_SERVICE_NAME%" >nul 2>&1
if %errorlevel% equ 0 (
    echo Служба остановлена.
) else (
    echo Служба не была запущена или не найдена — продолжаем.
)

:: === Удаление старых файлов ===
echo Удаляем старую версию приложения...
if exist "%WEBAPPS_DIR%\thread-trainer" (
    rmdir /s /q "%WEBAPPS_DIR%\thread-trainer"
)
if exist "%WEBAPPS_DIR%\thread-trainer.war" (
    del /f /q "%WEBAPPS_DIR%\thread-trainer.war"
)

:: === Копирование нового .war ===
echo Копируем новый thread-trainer.war...
copy /Y "%WAR_FILE%" "%WEBAPPS_DIR%\thread-trainer.war" >nul
if %errorlevel% equ 0 (
    echo Файл успешно скопирован.
) else (
    echo Ошибка при копировании!
    pause
    exit /b 1
)

:: === Запуск Tomcat ===
echo Запускаем службу Tomcat...
net start "%TOMCAT_SERVICE_NAME%" >nul 2>&1
if %errorlevel% equ 0 (
    echo Tomcat запущен.
) else (
    echo Не удалось запустить Tomcat. Запустите вручную через службы.
)

echo.
echo Готово! Приложение развёрнуто.
echo Откройте: http://localhost:8080/thread-trainer
echo.
echo Если есть ошибки, проверьте логи: %TOMCAT_HOME%\logs\catalina.out
pause