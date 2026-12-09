@echo off
setlocal
rem Запуск Task7-2
rem
rem   task7 -i input01.txt       консоль
rem   task7 -w -i input01.txt    окно
rem   task7 -h                   справка
rem
rem Классы проекта берутся из папки сборки IDEA, Maven или Gradle.
rem Библиотеки подключаются все, какие найдутся:
rem   - все jar из папки lib;
rem   - все jar, которые Maven копирует при сборке в target\dependency и target\lib;
rem   - commons-cli, forms_rt и jgoodies forms из .m2 (последняя версия).
rem Если чего-то не хватит, программа просто не запустится - java скажет, чего нет.
rem Java берётся из JAVA_HOME, если он задан, иначе из PATH.

rem запоминаем кодировку консоли ("Active code page: 866") и переключаем на UTF-8
for /f "tokens=2 delims=:" %%c in ('chcp') do set "OLD_CP=%%c"
set "OLD_CP=%OLD_CP: =%"
set "OLD_CP=%OLD_CP:.=%"
chcp 65001 >nul

set "MAIN=task.Main"
set "M2_LIBS=commons-cli\commons-cli com\intellij\forms_rt com\jgoodies\forms"

set "DIR=%~dp0"
set "DIR=%DIR:~0,-1%"
set "M2=%USERPROFILE%\.m2\repository"
rem Если java не находится или запускается не та версия, раскомментируйте строку ниже
rem и впишите папку, куда установлен JDK (в ней есть bin\java.exe):
::set "JAVA_HOME=C:\Program Files\Java\jdk-17"

set "JAVA=java"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java"

set "CP="
goto main

rem добавить путь в classpath, если он есть
:add
if exist "%~1" set "CP=%CP%;%~1"
exit /b 0

rem библиотека из .m2: %1 - путь артефакта, %2 - его имя;
rem в папке артефакта - папки версий, берём последнюю (по имени)
:add_m2
set "V="
for /f "delims=" %%v in ('dir /b /ad /o:n "%M2%\%~1" 2^>nul') do set "V=%%v"
if defined V call :add "%M2%\%~1\%V%\%~2-%V%.jar"
exit /b 0

:main
rem классы проекта: IDEA, Maven, Gradle
for %%f in ("%DIR%\*.iml") do call :add "%DIR%\out\production\%%~nf"
call :add "%DIR%\target\classes"
call :add "%DIR%\build\classes\java\main"

rem библиотеки из lib и из папок, куда их копирует Maven
for %%f in ("%DIR%\lib\*.jar" "%DIR%\target\dependency\*.jar" "%DIR%\target\lib\*.jar") do call :add "%%~ff"

rem библиотеки из .m2
for %%a in (%M2_LIBS%) do call :add_m2 "%%a" "%%~nxa"

rem вывод java - в UTF-8, как в консоли: sun.* для Java 8-17, без sun - для Java 18+
"%JAVA%" -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 ^
    -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 ^
    -cp "%CP:~1%" %MAIN% %*
set "CODE=%errorlevel%"
if defined OLD_CP chcp %OLD_CP% >nul
exit /b %CODE%
