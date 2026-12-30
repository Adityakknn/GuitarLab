# Urutan penyelesaian
```mermaid
sequenceDiagram
    actor Pelajar
    participant UI as LearningScreen
    participant L as Lesson
    participant A as MainActivity
    Pelajar->>UI: Pilih jawaban
    UI->>L: isCorrect(index)
    alt Benar
        UI->>A: onComplete(id)
        A->>A: Simpan gabungan ID selesai
    else Perlu diulang
        UI-->>Pelajar: Tampilkan petunjuk
    end
```
