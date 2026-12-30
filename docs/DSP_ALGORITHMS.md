# Deteksi nada
YinPitchDetector memakai jendela 4096 sampel, gerbang RMS setelah pengurangan rata-rata, fungsi beda YIN ternormalisasi kumulatif, ambang 0,12 dan interpolasi parabola. Rentang pencarian 65–1000 Hz. Input harus PCM ternormalisasi dan hasil null menyatakan inkonklusif.

Tes sintetis memeriksa enam senar standar dengan deviasi ±20 sen dan tanpa deviasi pada 44,1 dan 48 kHz. Kasus derau, hening dan sinyal lemah juga diperiksa. Akurasi pada rekaman gitar, harmonik dominan, transien, dan performa perangkat belum diukur.

Referensi algoritme: https://www.ee.columbia.edu/~dpwe/e6820/papers/deChevK02-yin.pdf
