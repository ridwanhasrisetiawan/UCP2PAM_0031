# TernakKU — RESTful API

Backend sistem manajemen katalog ternak: **Node.js + Express + Sequelize + MySQL**, dengan
autentikasi **JSON Web Token (JWT)** dan hashing password **bcrypt**.

- Nama: Ridwan Hasri Setiawan
- NIM: 20240140031
- Kelas: A
- Mata kuliah: Pengembangan Aplikasi Mobile 2026

## Struktur

```
src/
├── config/database.js       # koneksi Sequelize (dialect mysql)
├── controllers/             # auth.controller.js, hewan.controller.js
├── middlewares/
│   ├── auth.middleware.js   # verifikasi Bearer token (authorization)
│   └── validate.middleware.js
├── models/                  # Account.model.js, Hewan.model.js, index.js
├── routes/v1/               # auth.routes.js, hewan.routes.js
├── services/                # auth.service.js (bcrypt + jwt.sign), hewan.service.js
├── validations/             # auth.validation.js, hewan.validation.js
└── index.js                 # bootstrap Express + connectDB()
```

## Menjalankan

```bash
npm install
```

1. Buat database (tabel dibuat otomatis oleh `sequelize.sync()`):

```sql
CREATE DATABASE ternak CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Salin `.env.example` menjadi `.env`, lalu sesuaikan:

```bash
cp .env.example .env
```

3. Jalankan:

```bash
npm start        # atau npm run dev (nodemon)
```

Cek: `curl http://localhost:3000/health`

## Endpoint

| Method | Endpoint | Auth | Keterangan |
|---|---|---|---|
| POST | `/api/v1/auth/register` | - | `{ username, email, password }` |
| POST | `/api/v1/auth/login` | - | `{ email, password }` → `{ message, token, user }` |
| GET | `/api/v1/hewan` | Bearer | daftar hewan |
| GET | `/api/v1/hewan/:id` | Bearer | detail hewan |
| POST | `/api/v1/hewan` | Bearer | tambah hewan |
| PUT | `/api/v1/hewan/:id` | Bearer | ubah hewan |
| DELETE | `/api/v1/hewan/:id` | Bearer | hapus hewan |

Respons error:

- `401` → `{"message":"Akses ditolak, token tidak ada"}`
- `403` → `{"message":"Token tidak valid atau kadaluarsa"}`

## Tabel

**accounts** — `id` (UUID), `username` (unik), `password` (bcrypt), `email` (unik), timestamps.

**hewans** — `id`, `nama`, `jenis`, `tanggal_lahir` (date, nullable), `harga` (int),
`status` enum(`tersedia`,`terjual`) default `tersedia`, timestamps.

## Catatan keamanan

- Password di-hash `bcrypt` (10 salt round) dan tidak pernah dikembalikan pada respons.
- Token JWT berlaku `1d`, ditandatangani dengan `JWT_SECRET`.
- Seluruh endpoint `/hewan` dilindungi `auth.middleware.js` yang dipasang lewat `router.use()`.
- File `.env` tidak di-commit; gunakan `.env.example` sebagai template.
