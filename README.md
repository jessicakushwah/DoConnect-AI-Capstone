# DoConnect AI

DoConnect AI is a Java full stack developer discussion platform inspired by Stack Overflow. Users can ask technical questions, get AI-style answer and tag suggestions, post answers, join a general discussion chat, write blogs, and view analytics as an admin.

## Project Structure

```text
CapstoneProject/
|-- frontend-react/
|   |-- src/
|   |-- components/
|   |-- pages/
|   |-- services/
|   |-- context/
|   `-- utils/
|-- backend-springboot/
|   |-- controller/
|   |-- service/
|   |-- repository/
|   |-- entity/
|   |-- dto/
|   |-- security/
|   `-- exception/
|-- ai-service/
|   |-- flask/
|   `-- models/
|-- database/
|   `-- schema.sql
|-- screenshots/
|-- README.md
`-- deployment-links.txt
```

## Tech Stack

- React
- React Router
- Axios
- Context API
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- MySQL
- Swagger/OpenAPI
- Rule-based AI/NLP logic

## Main Features

- User registration and login
- JWT based authentication
- Role based access for USER, ADMIN, and MODERATOR
- Ask AI page for posting questions
- AI tag prediction
- AI answer suggestion
- Similar question recommendation
- Sentiment and moderation logic
- Recent questions shown first
- Answers for questions
- General Discussion chat room
- Blog module with categories
- Admin analytics dashboard
- Swagger API documentation

## AI Implementation

This project does not use external paid AI APIs like OpenAI or Gemini. AI features are implemented using rule-based NLP logic inside the Spring Boot backend.

Implemented AI-style features:

- keyword based tag prediction
- AI-style answer suggestion
- similar question recommendation
- text summarization
- grammar improvement
- sentiment analysis
- toxic/spam content detection

## Database Setup

Create the MySQL database:

```sql
CREATE DATABASE doconnect_ai;
```

Database configuration:

```text
database: doconnect_ai
username: root
password: 1234
```

The backend uses Hibernate `ddl-auto=update`, so tables are created/updated automatically when the backend starts.

## Run Backend

```powershell
cd "E:\Capstone Project\CapstoneProject\backend-springboot"
mvn spring-boot:run
```

Backend runs at:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

## Run Frontend

```powershell
cd "E:\Capstone Project\CapstoneProject\frontend-react"
npm install
npm run dev
```

Frontend runs at:

```text
http://localhost:5173
```

## Default Accounts

Admin account:

```text
email: admin@doconnect.ai
password: admin123
role: ADMIN
```

Normal user account:

```text
email: user@doconnect.ai
password: user123
role: USER
```

## Important Pages

```text
/                 Home page with recent questions
/ask              Ask AI question page
/chat             General Discussion chat
/blog             Blog page
/blog/new         Write Blog page
/analytics        Admin analytics dashboard
/login            Login page
/register         Register page
```

## Blog Categories

- Everything
- Productivity
- AI/ML
- Open Source
- Business Hub
- Company
- Releases
- Podcast
- Newsletter

## Notes

- If port `8080` is already in use, stop the old backend terminal before running again.
- If port `5173` is not opening, start the React frontend with `npm run dev`.
- Analytics is visible only to ADMIN or MODERATOR accounts.
- Normal users can ask questions, answer, chat, and write blogs.
