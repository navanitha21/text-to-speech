Text-to-Speech Application

Project Description

A web-based Text-to-Speech application developed using Java Spring Boot and HTML, CSS, and JavaScript. It converts user-entered text into speech audio using the Gemini Text-to-Speech API.

Technologies Used

- Java
- Spring Boot
- HTML
- CSS
- JavaScript
- Google Gemini API
- Maven
- Docker
- Render

Features

- Enter text to generate speech
- Convert text into audio
- Play generated audio
- User-friendly interface
- Backend REST API integration

API Endpoints

- GET "/api/health" – Check backend status
- GET "/api/voices" – Check voice API
- POST "/api/tts" – Generate speech

How to Run Locally

1. Clone the repository.
2. Open the project folder.
3. Configure your Gemini API key in "application.properties".
4. Run the application using:

./mvnw spring-boot:run

5. Open "http://localhost:8081" in your browser.

Deployment

The application is deployed using Render.

Author

Java Development Intern Project
