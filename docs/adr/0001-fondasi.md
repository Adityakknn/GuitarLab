# Satu modul untuk rilis awal
Gunakan namespace com.guitarlab.app. KMP menempatkan aturan kuis dan layar Compose di commonMain. Android membaca aset dan menyimpan ID selesai melalui SharedPreferences privat. Set ID mencegah penyelesaian berulang menggandakan hitungan. Saat riwayat latihan masuk ke Room, migrasi harus mempertahankan ID yang sudah selesai.
