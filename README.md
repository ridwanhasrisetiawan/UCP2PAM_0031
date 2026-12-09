# TernakKU — UCP 2 PAM 2026

Aplikasi Android untuk manajemen katalog ternak, dibangun dengan **Kotlin + Jetpack Compose**
dan terhubung ke **RESTful API Node.js/Express + MySQL** yang diamankan **JWT**.

- Nama: Ridwan Hasri Setiawan
- NIM: 20240140031
- Kelas: A
- Mata kuliah: Pengembangan Aplikasi Mobile 2026

## Fitur

| Fitur | Keterangan |
|---|---|
| Register | username (min. 3, tanpa spasi), email, password (min. 8) |
| Login | email + password, token JWT disimpan di DataStore |
| Katalog (CRUDS) | daftar, detail, tambah, ubah, hapus |
| Statistik | total ternak, tersedia, terjual, nilai stok tersedia |
| Pencarian | filter berdasarkan nama / jenis / status |
| Sesi | token dipulihkan otomatis saat aplikasi dibuka kembali |

Semua endpoint `/hewan` wajib menyertakan header `Authorization: Bearer <token>`
(401 jika tidak ada, 403 jika token tidak valid/kadaluarsa).

## Arsitektur MVVM

```
Screen (Compose)  ->  ViewModel (StateFlow / mutableStateOf)
                  ->  Repository
                  ->  ApiService (Retrofit) + OkHttp interceptor JWT
                  ->  REST API
```

```
app/src/main/java/com/example/ternakku/
├── MainActivity.kt              # entry point
├── ServiceLocator.kt            # pembuatan ApiService, SessionManager, Repository
├── data/
│   ├── local/SessionManager.kt  # DataStore: simpan & pulihkan JWT
│   ├── model/Models.kt          # data class request/response
│   ├── remote/
│   │   ├── ApiClient.kt         # Retrofit + interceptor Authorization
│   │   ├── ApiService.kt        # definisi endpoint
│   │   ├── ApiResult.kt         # pembungkus hasil + mapping error
│   │   └── TokenHolder.kt       # token di memori untuk interceptor
│   └── repository/              # AuthRepository, HewanRepository
├── ui/
│   ├── components/              # komponen desain reusable
│   ├── navigation/              # Routes + NavHost
│   ├── theme/                   # warna, tipografi, shape
│   └── view/
│       ├── auth/                # LoginScreen, RegisterScreen
│       └── hewan/               # HewanListScreen, HewanFormScreen
├── util/Formatter.kt            # format Rupiah
└── viewmodel/                   # AuthViewModel, HewanViewModel, HewanFormViewModel
```

## Menjalankan

1. Backend: `npm install` lalu `npm start` pada folder API (port 3000), database MySQL `ternak`.
2. Emulator harus bisa menjangkau backend:

```bash
adb reverse tcp:3000 tcp:3000
```

3. Build & install:

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`BASE_URL` diatur di `data/remote/ApiClient.kt`
(default `http://127.0.0.1:3000/api/v1/`).

## Tangkapan layar

Lihat folder [`docs/tampilan`](docs/tampilan).
