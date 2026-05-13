# NotesAppAI ✨

#### Nama : Muharyan Syaifullah
#### NIM  : 123140045
#### Kelas: PAM RB

## Deskripsi
**NotesAppAI** adalah aplikasi pencatat cerdas berbasis **Kotlin Multiplatform (KMP)** dan **Compose Multiplatform** yang terintegrasi dengan **Gemini AI**. Aplikasi ini dirancang untuk mempermudah pengguna dalam mencatat ide, tugas, atau informasi penting, serta memberikan fitur perangkuman otomatis berbasis kecerdasan buatan.

Aplikasi ini mendukung penyimpanan lokal menggunakan **Room Database**, memastikan data tetap aman bahkan tanpa koneksi internet, sementara fitur AI Summary membantu pengguna mendapatkan intisari dari catatan panjang secara instan.

## Fitur Utama
- **Manajemen Catatan**: Tambah, lihat, dan hapus catatan dengan antarmuka yang bersih.
- **AI Summarization**: Integrasi dengan **Gemini 1.5 Flash** untuk merangkum catatan panjang menjadi ringkasan singkat (2-3 kalimat) dalam Bahasa Indonesia.
- **Bottom Navigation**: Navigasi intuitif dengan 3 halaman utama:
    - 📝 **Notes**: Halaman utama untuk mengelola semua catatan.
    - ❤️ **Favorites**: Halaman khusus untuk catatan favorit.
    - 👤 **Profile**: Informasi pengembang dan pengaturan aplikasi.
- **Settings & Customization** (Terletak di halaman Profile):
    - 🌗 **Dark Mode Support**: Mendukung Mode Terang (Light), Gelap (Dark), dan mengikuti Sistem.
    - 🔃 **Flexible Sorting**: Urutkan catatan berdasarkan Terbaru, Terlama, atau berdasarkan Judul (A-Z & Z-A).
- **Offline First**: Menggunakan **Room** untuk penyimpanan data lokal yang persisten.

## Teknologi yang Digunakan
- **Kotlin Multiplatform (KMP)**: Berbagi logika bisnis di platform Android dan iOS.
- **Compose Multiplatform**: UI yang konsisten dan modern di berbagai platform.
- **Koin**: Dependency Injection framework.
- **Gemini AI API**: Mesin perangkum teks cerdas.
- **Room Database**: Penyimpanan data lokal yang efisien.
- **Ktor**: Networking untuk komunikasi dengan Gemini API.
- **Kotlinx DateTime**: Manajemen waktu dan tanggal untuk fitur pengurutan.
- **MockK & Turbine**: Framework untuk Unit Testing dan Flow Testing.

## Implementasi Dependency Injection (Koin)
Aplikasi ini menggunakan **Koin** sebagai framework Dependency Injection untuk mengelola siklus hidup objek dan mempermudah testing.

### Daftar Koin Modules
1. **dataModule**:
   - `GeminiService`: Service untuk interaksi dengan Gemini AI API.
   - `NotesRepository`: Abstraksi repository data.
   - `NotesRepositoryImpl`: Implementasi repository yang menggabungkan Local (Room) dan Remote (Gemini).
   - `NoteDao`: Data Access Object untuk database Room.
2. **viewModelModule**:
   - `NotesViewModel`: ViewModel yang mengelola UI State dan berinteraksi dengan repository.
3. **platformModule**:
   - `NoteDatabase`: Inisialisasi database Room secara platform-specific (Android & iOS).

## Unit Testing & UI Testing
Pengujian dilakukan untuk memastikan logika bisnis dan antarmuka berjalan sesuai harapan.

### Test Cases

#### Repository Tests (NotesRepositoryTest)
1. `getAllNotes_shouldReturnNotesFromDao`: Memastikan data dari DAO dialirkan dengan benar.
2. `saveNote_shouldCallDaoInsert`: Memastikan fungsi simpan memanggil insert pada DAO.
3. `updateNote_shouldCallDaoInsert`: Memastikan update memanggil insert pada DAO.
4. `deleteNote_shouldCallDaoDelete`: Memastikan hapus memanggil delete pada DAO.
5. `summarizeNote_shouldReturnSuccessWhenServiceSucceeds`: Memastikan integrasi Gemini service mengembalikan hasil sukses.

#### ViewModel Tests (NotesViewModelTest - menggunakan MockK)
1. `initialState_shouldHaveEmptyNotes`: Memastikan state awal bersih.
2. `addNote_shouldCallRepositorySaveNote`: Memeriksa apakah ViewModel memanggil fungsi repository yang benar saat menambah catatan.
3. `deleteNote_shouldCallRepositoryDeleteNote`: Memeriksa interaksi hapus ke repository.
4. `summarizeNote_shouldUpdateStateWithSummary`: Memastikan state UI diperbarui setelah ringkasan AI diterima.

#### Flow Tests (Turbine)
1. Menggunakan **Turbine** dalam `NotesViewModelTest` untuk menguji aliran data `uiState`.
2. Verifikasi emisi state pada fungsi `summarizeNote`.

#### UI Tests (NotesScreenTest - menggunakan Compose Test)
1. `testAddNoteFlow`: Mengetik judul/isi dan menekan tombol simpan.
2. `testDisplayNotes`: Memastikan item catatan muncul di layar saat ada data.
3. `testEmptyState`: Menampilkan pesan "Belum ada catatan favorit" pada tab favorit yang kosong.

### Cara Menjalankan Test
1. Klik kanan pada folder `composeApp/src/androidUnitTest`.
2. Pilih **Run 'Tests in ...'**.
3. Hasil coverage dapat dilihat dengan memilih **Run 'Tests in ...' with Coverage**.

## AI Integration & Prompt Engineering
Aplikasi menggunakan prompt yang dioptimalkan untuk menghasilkan ringkasan yang akurat:
- **Prompt**: "Ringkas catatan berikut dalam 2–3 kalimat, gunakan Bahasa Indonesia yang singkat dan jelas, fokus pada poin utama."
- **Fallback**: Jika terjadi limitasi kuota atau gangguan API, aplikasi menyediakan mekanisme error handling yang informatif kepada pengguna.

## Cara Menjalankan
1. Pastikan file `local.properties` di root project sudah berisi API Key Gemini:
   ```properties
   GEMINI_API_KEY=YOUR_API_KEY_HERE
   ```
2. Buka project di Android Studio.
3. Lakukan **Gradle Sync**.
4. Jalankan pada emulator Android atau perangkat iOS.

## Screenshot
*(Tambahkan screenshot aplikasi di sini)*
