# Ketertelusuran persyaratan
| ID | Kriteria penerimaan | Implementasi dan pengujian |
|---|---|---|
| L-01 | Materi tersedia dalam mode pesawat | Dua paket v2 disertakan. Uji perangkat tertunda |
| L-02 | Hanya jawaban kunci menyelesaikan kuis | Lesson.isCorrect, LessonTest |
| L-03 | Pengulangan tidak menggandakan progres | Set ID privat. Uji restart tertunda |
| L-04 | Pelajaran lanjutan menampilkan prasyarat. Progres terdahulu bisa ditinjau | Lesson.isAvailable, LessonTest, validator graf |
| U-01 | Onboarding bisa disimpan atau dilewati dan diedit kembali | ProfileScreen, ProfileStore. Skenario lifecycle di TEST_PLAN |
| U-02 | Profil termasuk bahasa tetap dapat dibaca walaupun satu bidang usang | LearnerProfileTest |
| U-03 | Lima tujuan navigasi mempunyai fungsi yang dapat digunakan | PracticeNavigation. Uji UI tertunda |
| T-01 | Pencari nada dan latihan teori menggunakan setelan standar untuk senar 1–6, fret 0–12 | StandardFretboardTest |
| P-01 | APK tanpa izin internet | Periksa izin pada APK akhir setiap build rilis |
| A-01 | Sinyal lemah menghasilkan penilaian inkonklusif | Backlog DSP |
| T-02 | Semua bentuk akor menghasilkan himpunan nada rumusnya dan bass inversi yang benar | ChordLibraryTest, 18 akor dan 20 bentuk |
| T-03 | Orientasi kidal membalik urutan visual senar, termasuk deskripsi pembaca layar | ChordLibraryTest dan ChordDiagram. TalkBack menunggu perangkat |
| T-04 | Klik metronom 30–300 BPM mengikuti posisi sampel, aksen awal birama dan subdivisi | MetronomePatternTest. Jitter perangkat belum diukur |
