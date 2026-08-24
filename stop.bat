:: stop.bat
@echo off
taskkill /f /im java.exe /im node.exe
echo Services stopped.