@echo off
cd backend
start /b "" mvn spring-boot:run > backend.log 2>&1
cd ..
cd frontend
start /b npm run dev > frontend.log 2>&1
cd ..
timeout /t 1
start http://localhost:5173
exit