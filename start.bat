@echo off
echo starting backend...
cd backend
start /b mvn spring-boot:run > backend.log 2>&1
cd ..
echo starting frontend...
cd frontend
npm run dev