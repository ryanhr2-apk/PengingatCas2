# Pengingat Cas (Battery Full Reminder)

Aplikasi Android sederhana: memutar suara pengingat (bisa pilih file MP3 custom
dari memori internal/eksternal HP) saat baterai selesai dicas sampai 100%.

## Cara pakai project ini
1. Buka Android Studio (versi terbaru, disarankan pakai JDK 17).
2. File > Open > pilih folder `PengingatCas` ini.
3. Tunggu proses "Gradle Sync" selesai (butuh koneksi internet saat sync
   pertama kali, karena Gradle mengunduh dependency).
4. Sambungkan HP Android (mode USB debugging) atau pakai emulator, lalu klik Run ▶.

## Cara kerja aplikasi
- Buka aplikasi, tekan tombol **"Pilih Suara Pengingat (MP3)"** untuk memilih
  file suara dari memori HP (mendukung format audio termasuk MP3).
- Setelah itu, aplikasi cukup dibiarkan terpasang (tidak perlu selalu dibuka).
- Saat charger dicolokkan, aplikasi mulai memantau level baterai di latar
  belakang (lewat foreground service, ditandai notifikasi kecil "Memantau
  pengisian daya").
- Begitu baterai mencapai 100% sambil masih dicas, suara yang dipilih akan
  diputar berulang (looping) + muncul notifikasi "Baterai Penuh 100%" dengan
  tombol **Hentikan Suara**.
- Jika charger dicabut sebelum 100%, pemantauan otomatis berhenti.

## Cara dapat file .apk otomatis lewat GitHub Actions (tanpa install Android Studio)
Project ini sudah dilengkapi workflow `.github/workflows/build-apk.yml` yang
akan meng-compile APK secara otomatis di server GitHub setiap kali kode
di-push.

Langkah-langkahnya:
1. Buat akun GitHub kalau belum punya (gratis) di https://github.com
2. Buat repository baru (New repository), kosongkan (jangan centang "Add README").
3. Upload seluruh isi folder `PengingatCas` ini ke repo tersebut. Caranya
   paling gampang lewat browser: buka halaman repo → klik **"uploading an
   existing file"** → seret semua file/folder dari `PengingatCas` ke situ →
   klik **Commit changes**.
   (Kalau terbiasa `git`, bisa juga: `git init`, `git add .`,
   `git commit -m "init"`, `git remote add origin <url-repo>`,
   `git push -u origin main`.)
4. Setelah ter-upload, buka tab **Actions** di repo tersebut. Workflow
   "Build APK" akan otomatis berjalan (atau klik **Run workflow** kalau
   belum jalan sendiri).
5. Tunggu sampai selesai (tanda centang hijau), lalu scroll ke bawah ke
   bagian **Artifacts** → unduh **PengingatCas-debug-apk.zip**.
6. Di dalam zip itu ada file `.apk` — itulah yang bisa langsung dipasang
   ke HP Android (aktifkan dulu "Izinkan instal dari sumber tidak dikenal"
   di pengaturan HP saat memasangnya, karena bukan dari Play Store).

## Catatan penting
- Minimum Android 8.0 (API 26).
- Untuk Android 13 ke atas, aplikasi akan meminta izin notifikasi saat
  pertama dibuka — izinkan supaya notifikasi & suara muncul.
- Beberapa merk HP (Xiaomi/MIUI, Oppo, Vivo, dsb.) punya battery optimizer
  agresif yang bisa mematikan aplikasi latar belakang. Jika suara tidak
  muncul, buka pengaturan baterai HP dan matikan optimasi baterai /
  aktifkan "izinkan berjalan di latar belakang" untuk aplikasi ini.
- Ini adalah source code project, bukan file APK siap pasang. Perlu di-build
  dulu lewat Android Studio (Build > Build Bundle(s)/APK(s) > Build APK(s)).
