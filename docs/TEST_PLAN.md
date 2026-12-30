# Pengujian
Jalankan validator konten, kompilasi APK debug dan unit test. Periksa izin pada APK akhir. Uji domain meliputi kunci kuis, pemulihan profil, nilai profil yang sudah tidak dikenal, penomoran senar, nada oktaf, serta rentang fret.

## Skenario emulator atau perangkat
1. Pada pemasangan baru, putar perangkat saat mengisi profil. Lewati onboarding dan buka kembali aplikasi. Setelah restart, beranda harus tampil dengan sasaran 10 menit.
2. Ubah semua pilihan dari Pengaturan, simpan, lalu buka kembali. Uji juga pembatalan setelah mengubah beberapa pilihan. Bahasa antarmuka dan materi harus sama dengan pilihan tersimpan.
3. Pada pemasangan dengan data dari versi awal, verifikasi bahwa kuis yang sudah selesai tetap muncul di tab Progres setelah onboarding dan penggantian bahasa.
4. Aktifkan mode pesawat. Buka pelajaran, jawab salah, baca petunjuk, jawab benar, lalu ulangi. Hitungan harus bertambah sekali. Periksa kembali setelah rotasi dan restart.
5. Di Alat, pilih senar 6 fret 12 dan periksa E3. Di Latihan, coba jawaban salah lalu benar. Ganti tab dan kembali sebelum pindah ke soal berikut. Periksa pembacaan label dan pilihan dengan TalkBack.
6. Kembalikan konfigurasi perangkat setelah pemeriksaan.

## Akor dan metronom di perangkat
Pilih Alat lalu Pustaka akor. Pada C/E, bandingkan bass senar E terbuka dengan bass C pada bentuk pertama. Putar perangkat, ubah preferensi tangan dan periksa bahwa posisi senar tercermin, sedangkan bunyi tetap sama. Periksa deskripsi TalkBack, termasuk senar bisu pada C. Beralih alat dan masuk latar saat pratinjau dimainkan.

Pada metronom pilih 3/4, 120 BPM dan dua bunyi per ketukan. Periksa aksen ketukan pertama, enam klik per birama, tanda visual, perubahan tempo dan penghentian saat keluar alat. Ukur jarak antarklik dari rekaman keluaran perangkat sebelum melaporkan jitter atau latensi.
