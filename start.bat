@echo off
rem Startet CityFeedback mit Docker Compose (Windows, Doppelklick oder Eingabeaufforderung).
rem Ruft start.ps1 auf, ohne dass die PowerShell-Ausfuehrungsrichtlinie geaendert werden muss.
rem   start.bat              fragt, ob lokal gebaut oder aus der Registry gezogen wird
rem   start.bat build        lokal bauen und starten
rem   start.bat pull [TAG]   aus der GitHub Container Registry ziehen und starten
rem   start.bat stop         stoppen
rem   start.bat logs         Logs anzeigen
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start.ps1" %*
set "EXITCODE=%ERRORLEVEL%"
rem Bei Doppelklick bleibt das Fenster offen, damit man die Ausgabe lesen kann
echo %CMDCMDLINE% | find /i "/c" >nul && pause
exit /b %EXITCODE%
