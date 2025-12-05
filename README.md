===============================
Backend (Spring Boot)
===============================

Java 17 or 21
Maven 3.8+
MySQL 8+
Dependencies (in pom.xml):
- spring-boot-starter-web
- spring-boot-starter-data-jpa
- mysql-connector-j
- jackson-databind

===============================
Python – Local Whisper (Optional)
===============================

Python 3.10+
pip install -r requirements.txt

whisper
torch
soundfile
openai
flask

Start Whisper Server:
python whisper_server.py

===============================
Frontend (React)
===============================

Node.js 18+
Create app:
npx create-react-app frontend

Install dependencies:
npm install bootstrap

Run:
npm start

===============================
MySQL Setup
===============================

CREATE DATABASE meeting_tasks;
Update application.properties:
 - username
 - password
 - jdbc URL

===============================
Backend Endpoints
===============================
POST /api/process
GET /api/tasks

===============================
Important Notes
===============================
- Enable CORS for React
- FormData keys must be:
  audio, teamMembers
- Whisper server must run before task extraction
- Keep audio files < 50MB unless updated
- JSON must be valid array of team members
