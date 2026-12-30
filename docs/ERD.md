# Model progres
```mermaid
erDiagram
    LESSON ||--o| COMPLETION : memiliki
    LESSON { string id PK }
    COMPLETION { string lessonId PK }
```
Diagram menjelaskan hubungan logis. Pada versi awal, LESSON dibaca dari JSON dan COMPLETION diwakili set ID di penyimpanan privat.
