# DevAssist AI RAG

DevAssist AI is the main project. This backend indexes the supporting applications and answers developer questions with source references.

## Supporting Apps

- LogiCore OMS / FreightCore: Spring Boot logistics backend.
- TenantTrack Portal / TrackBridge: Angular customer tracking portal.

## Free MVP Behavior

This version does not require paid AI credits. It uses local source-file indexing and keyword retrieval so the demo works on any laptop.

Gemini can be added after the MVP by sending the retrieved chunks to Gemini API and returning the model answer with the same references.

## Run

```text
cd devassist-ai-rag
mvn spring-boot:run
```

Open:

```text
http://localhost:8090
```

API:

```text
POST http://localhost:8090/api/rag/index
GET  http://localhost:8090/api/rag/status
POST http://localhost:8090/api/rag/ask
```

Sample ask body:

```json
{
  "question": "Which API does TenantTrack use to track a shipment?"
}
```

