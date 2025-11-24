@echo off
echo Compiling...
if not exist bin mkdir bin
javac -d bin src/com/voting/model/*.java src/com/voting/service/*.java src/com/voting/Main.java
if %errorlevel% neq 0 (
    echo Compilation Failed!
    pause
    exit /b %errorlevel%
)
echo Compilation Success!
echo Running Secure Voting System...
java -cp bin com.voting.Main
pause
