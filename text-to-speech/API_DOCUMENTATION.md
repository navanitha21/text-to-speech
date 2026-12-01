API Documentation

Base URL

"https:// https://text-to-speech-3ewv.onrender.com"

1. Health Check

- Method: GET
- Endpoint: "/api/health"
- Description: Checks whether the backend is working.
- Expected Response: "Backend is working!"

2. Voice API

- Method: GET
- Endpoint: "/api/voices"
- Description: Checks the voice API endpoint.
- Expected Response: "Voice API is working!"

3. Text-to-Speech

- Method: POST
- Endpoint: "/api/tts"
- Description: Converts text into speech audio.
- Content-Type: "application/json"
- Response: "audio/wav"

Request

{
  "text": "Hello, welcome to Text To Speech"
}

Response

Generated WAV audio file.

Error Handling

The API returns an error if speech generation fails or the request is invalid.

Authentication

Gemini API key is configured securely through Render Environment Variables.
