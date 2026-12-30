# Arsitektur GuitarLab
```mermaid
flowchart LR
    Profile[ProfileStore Android] -->|profil awal| Activity[MainActivity]
    Activity --> Form[ProfileScreen]
    Form -->|simpan atau lewati| Profile
    Activity -->|bahasa dan aset lokal| Navigation[PracticeNavigation]
    Navigation --> Learning[LearningScreen]
    Learning --> Rule[Lesson.isCorrect]
    Rule -->|selesai| Progress[learning/completed]
    Navigation --> Theory[StandardFretboard]
```

commonMain memuat model profil, aturan kuis, layar pelajaran, dan perhitungan nada. androidMain menangani resource terjemahan, lifecycle, navigasi Compose dan SharedPreferences privat. Profil dan progres menggunakan berkas terpisah. Bahasa yang disimpan memilih konteks resource untuk materi maupun antarmuka. Tujuan navigasi, isian profil, dan pilihan latihan menggunakan saved state Android. Alat pencari nada dan latihan teori berbagi perhitungan yang sama.

Di commonMain, ChordLibrary mengacu ke StandardFretboard untuk nada tiap senar. ChordDiagram menggambar posisi dari data bentuk yang sama dengan ChordPreview. MetronomePattern menghitung pulsa dan PCM; androidMain menghubungkan keduanya ke AudioTrack serta mengelola pembatalan pemutaran.
