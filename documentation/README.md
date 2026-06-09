# Movie Mania — Dokumentasi Lengkap

Dokumentasi aplikasi **Movie Mania**, aplikasi Android untuk browsing film menggunakan data dari [The Movie Database (TMDB)](https://www.themoviedb.org/).

## Daftar Isi

1. [Ringkasan](#ringkasan)
2. [Pengenalan & Setup](#pengenalan--setup)
3. [Arsitektur](#arsitektur)
4. [Struktur Proyek](#struktur-proyek)
5. [Fitur & Alur Layar](#fitur--alur-layar)
6. [Data, API & Database](#data-api--database)
7. [UI, Tema & Komponen](#ui-tema--komponen)
8. [Panduan Pengembangan](#panduan-pengembangan)

---

## Ringkasan

| Item | Detail |
|------|--------|
| **Package** | `com.project.moviemania` |
| **Min SDK** | 23 (Android 6.0) |
| **Target SDK** | 36 |
| **Bahasa** | Kotlin |
| **UI** | XML + ViewBinding (bukan Compose) |
| **Arsitektur** | MVVM + Single Activity |
| **DI** | Koin |
| **Networking** | Retrofit + OkHttp + Moshi |
| **Gambar** | Glide |
| **Paging** | Paging 3 |
| **Database** | Room (favorit offline) |
| **Navigasi** | Navigation Component + Bottom Nav |

### Tech Stack

```
┌─────────────────────────────────────────────┐
│                  UI Layer                   │
│  Fragment + XML + ViewBinding + Material 3  │
├─────────────────────────────────────────────┤
│              ViewModel Layer                │
│        StateFlow / PagingData / Flow        │
├─────────────────────────────────────────────┤
│             Repository Layer                │
│              MovieRepository                │
├──────────────────┬──────────────────────────┤
│   Remote (TMDB)  │   Local (Room)           │
│ Retrofit + Moshi │ FavoriteDao              │
└──────────────────┴──────────────────────────┘
```

> Data film disediakan oleh TMDB. Patuhi [Terms of Use TMDB](https://www.themoviedb.org/documentation/api/terms-of-use) saat mempublikasikan aplikasi.

---

## Pengenalan & Setup

### Apa itu Movie Mania?

**Movie Mania** adalah aplikasi Android untuk mengeksplorasi film dari TMDB. Pengguna dapat:

- Melihat banner film acak, daftar *Upcoming*, dan *Top Rated* di Home
- Membuka detail film (sinopsis, genre, rating, trailer, review)
- Menyimpan film ke favorit secara offline (Room)
- Mengganti tema Light / Dark / System di Settings

Aplikasi dibangun dengan gaya kode **mid-level**: cukup terstruktur (MVVM, Repository, DI) tanpa over-engineering.

### Requirement

| Tool | Versi Minimum |
|------|---------------|
| Android Studio | Ladybug atau lebih baru |
| JDK | 11 |
| Gradle | Sesuai wrapper proyek |
| Akun TMDB | Untuk API key gratis |

### Setup Proyek

**1. Clone / buka proyek** — buka folder `MovieMania/` di Android Studio.

**2. Dapatkan API Key TMDB**

1. Daftar/login di [themoviedb.org](https://www.themoviedb.org/)
2. Buka **Settings → API** → buat API key (Developer)
3. Salin API key (v3 auth)

**3. Konfigurasi `local.properties`**

```properties
sdk.dir=/path/to/Android/sdk
TMDB_API_KEY=your_api_key_here
```

> **Penting:** `local.properties` sudah di-gitignore. Jangan commit API key ke repository.

API key di-inject ke `BuildConfig.TMDB_API_KEY` lewat `app/build.gradle.kts`:

```kotlin
val apiKey = localProps.getProperty("TMDB_API_KEY", "")
buildConfigField("String", "TMDB_API_KEY", "\"$apiKey\"")
```

**4. Sync & Build**

```bash
./gradlew assembleDebug
```

### Menjalankan Aplikasi

1. Pilih device/emulator (min API 23)
2. Run `app`
3. Pastikan device punya koneksi internet
4. Home akan load banner, upcoming, dan top rated dari TMDB

### Build Variant

| Variant | Keterangan |
|---------|------------|
| `debug` | Logging HTTP BASIC aktif, optimasi nonaktif |
| `release` | Logging HTTP dimatikan |

### Permission

| Permission | Fungsi |
|------------|--------|
| `INTERNET` | Akses API TMDB & gambar |
| `ACCESS_NETWORK_STATE` | Cek ketersediaan jaringan |

Tidak ada permission storage — favorit disimpan di Room, gambar di-cache Glide.

---

## Arsitektur

### Pola Utama: MVVM + Single Activity

Aplikasi memakai **satu Activity** (`MainActivity`) dan banyak **Fragment** untuk setiap layar. Logika bisnis ada di **ViewModel**, akses data lewat **Repository**.

```
┌──────────────┐     observe      ┌──────────────┐     call      ┌─────────────────┐
│   Fragment   │ ◄─────────────── │  ViewModel   │ ────────────► │ MovieRepository │
│   (View)     │   StateFlow /    │              │   suspend /   │                 │
│              │   PagingData     │              │   Flow        │                 │
└──────────────┘                  └──────────────┘               └────────┬────────┘
                                                                          │
                                                    ┌─────────────────────┴─────────────────────┐
                                                    ▼                                           ▼
                                            ┌──────────────┐                          ┌──────────────┐
                                            │   TmdbApi    │                          │ FavoriteDao  │
                                            │  (Retrofit)  │                          │   (Room)     │
                                            └──────────────┘                          └──────────────┘
```

### Lapisan Aplikasi

**UI Layer (`ui/`)**

- **Fragment** — menampilkan layout XML, mengamati ViewModel
- **Adapter** — RecyclerView + PagingDataAdapter
- **ViewBinding** — binding view tanpa `findViewById`
- **LoadState** — sealed interface untuk Loading / Success / Error

**ViewModel Layer**

| ViewModel | Tanggung jawab |
|-----------|----------------|
| `HomeViewModel` | Banner + upcoming + paging top rated |
| `MovieDetailViewModel` | Detail film, review paging, status favorit |
| `FavoritesViewModel` | Daftar favorit dari Room |

**Data Layer (`data/`)**

- `MovieRepository` — satu pintu akses data (API + Room)
- `TmdbApi` — interface Retrofit
- `TmdbPagingSource` — generic PagingSource untuk infinite scroll
- `Dto.kt` / `Models.kt` — model JSON & domain
- `FavoriteDao` — CRUD favorit offline

**Dependency Injection (`di/`)** — Koin mengelola network, database, repository, viewModel.

### Alur Data Reaktif

**StateFlow** (header home):

```kotlin
private val _header = MutableStateFlow<LoadState<HomeHeader>>(LoadState.Loading)
val header: StateFlow<LoadState<HomeHeader>> = _header.asStateFlow()
```

**Paging 3** (infinite scroll):

```kotlin
Pager(config = PagingConfig(pageSize = 20)) { TmdbPagingSource { page -> ... } }.flow
```

**Room Flow** (favorit real-time):

```kotlin
fun observeAll(): Flow<List<FavoriteEntity>>
```

### Prinsip Desain

| Prinsip | Implementasi |
|---------|--------------|
| Single source of truth | `MovieRepository` untuk semua data film |
| Separation of concerns | Fragment hanya UI, ViewModel hanya state & logic |
| Offline favorit | Room terpisah dari API, tidak sync ke cloud |
| Error handling terpusat | `mapNetworkError()` di Repository |
| Gambar efisien | Glide dengan resize + disk cache + clear on recycle |

### Diagram Navigasi

```mermaid
flowchart TD
    A[MainActivity] --> B[Bottom Nav]
    B --> C[HomeFragment]
    B --> D[FavoritesFragment]
    B --> E[SettingsFragment]
    C --> F[MovieDetailFragment]
    D --> F
```

Navigasi ke detail lewat `bundleOf("movieId" to id)` ke `movieDetailFragment`.

---

## Struktur Proyek

### Struktur Folder Utama

```
MovieMania/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/project/moviemania/
│       │   ├── MainActivity.kt
│       │   ├── MovieManiaApp.kt
│       │   ├── data/
│       │   ├── di/
│       │   └── ui/
│       └── res/
├── gradle/
├── documentation/
├── local.properties              # API key (gitignored)
└── settings.gradle.kts
```

### Paket Kotlin

| Lokasi | File penting |
|--------|--------------|
| Root | `MovieManiaApp.kt`, `MainActivity.kt` |
| `data/` | `MovieRepository.kt`, `TmdbApi.kt`, `TmdbPagingSource.kt`, `Dto.kt`, `Models.kt` |
| `data/local/` | `AppDatabase.kt`, `FavoriteDao.kt` |
| `di/` | `AppModule.kt` |
| `ui/home/` | HomeFragment, HomeViewModel, adapters |
| `ui/detail/` | MovieDetailFragment, MovieDetailViewModel, ReviewAdapter |
| `ui/favorites/` | FavoritesFragment, FavoritesViewModel, FavoriteAdapter |
| `ui/settings/` | SettingsFragment, ThemePrefs |
| `ui/common/` | Extensions (Glide), LoadState, FooterLoadStateAdapter |

### Layout XML

| Layout | Dipakai di |
|--------|------------|
| `activity_main.xml` | NavHost + bottom nav |
| `fragment_home.xml` | Home — satu RecyclerView (ConcatAdapter) |
| `item_home_header.xml` | Banner + upcoming |
| `item_movie.xml` | Card film vertikal (top rated, favorit) |
| `item_movie_horizontal.xml` | Card film horizontal (upcoming) |
| `fragment_movie_detail.xml` | Detail film |
| `fragment_favorites.xml` | Tab favorit |
| `fragment_settings.xml` | Pengaturan tema |
| `item_review.xml` | Item review |
| `item_load_state.xml` | Footer paging |

**Catatan:** Layout memakai `ConstraintLayout` dan `LinearLayout` saja.

### Dependensi Utama

AndroidX, Material, Navigation, Lifecycle, Coroutines, Retrofit, OkHttp, Moshi, Paging 3, Glide, Room, Koin, SwipeRefreshLayout.

---

## Fitur & Alur Layar

### Bottom Navigation

| Tab | Fragment | Fungsi |
|-----|----------|--------|
| **Home** | `HomeFragment` | Dashboard film |
| **Favorite** | `FavoritesFragment` | Film tersimpan offline |
| **Settings** | `SettingsFragment` | Pilih tema |

Bottom nav **disembunyikan** saat membuka Detail.

### Home

1. **Banner** — film acak dari `now_playing`, prioritas yang punya backdrop
2. **Upcoming** — list horizontal (~20 film), poster + ⭐ rating + tahun
3. **Top Rated** — infinite scroll, poster + judul + ⭐ rating + **genre** + tahun

Scroll seluruh halaman sebagai satu kesatuan via `ConcatAdapter`:

```
HomeHeaderAdapter + TopRatedAdapter + FooterLoadStateAdapter
```

### Detail Film

| Elemen | Sumber |
|--------|--------|
| Backdrop + poster | TMDB image path |
| Genre | `genres[]` dari API detail |
| Rating ⭐ | `vote_average` |
| Trailer | Thumbnail YouTube → tap buka app/browser |
| Review | Paging `/movie/{id}/reviews` |
| Favorit | Ikon hati → simpan/hapus di Room |

Trailer dipilih: Trailer → Teaser → Clip → Featurette.

### Favorit

Data dari Room, urut terbaru. Tap → detail (genre di-fetch ulang).

### Settings

Light (default) / Dark / System — disimpan di SharedPreferences.

### State UI

```kotlin
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Success<T>(val data: T) : LoadState<T>
    data class Error(val message: String) : LoadState<Nothing>
}
```

### User Flow

```mermaid
sequenceDiagram
    participant U as User
    participant H as HomeFragment
    participant VM as HomeViewModel
    participant R as MovieRepository
    participant API as TMDB API

    U->>H: Buka app
    H->>VM: collect header & topRated
    VM->>R: fetchHomeHeader()
    R->>API: now_playing + upcoming
    API-->>R: JSON
    R-->>VM: HomeHeader (banner random)
    VM-->>H: LoadState.Success
    U->>H: Scroll ke bawah
    R->>API: top_rated?page=N
    API-->>H: PagingData (20 film/halaman)
```

---

## Data, API & Database

### TMDB API

**Base URL:** `https://api.themoviedb.org/3/`

| Endpoint | Fungsi |
|----------|--------|
| `genre/movie/list` | Cache nama genre |
| `movie/now_playing` | Banner Home |
| `movie/upcoming` | Section Upcoming |
| `movie/top_rated` | Top Rated (paging) |
| `movie/{id}` | Detail + trailer |
| `movie/{id}/reviews` | Review (paging) |

**Gambar:** Poster `w500`, Backdrop `w780` — helper di `ImageUrls`.

### Model Data

| Model | Field penting |
|-------|---------------|
| `MovieSummary` | id, title, poster, rating, releaseDate, genres |
| `MovieDetail` | + tagline, runtime, trailerKey, genres |
| `HomeHeader` | featured + upcoming |
| `Review` | author, content, rating |

**Genre:** List pakai `genre_ids` + `genreMap()`. Detail pakai `genres[]` langsung.

### MovieRepository — Method Utama

| Method | Return |
|--------|--------|
| `fetchHomeHeader()` | Banner random + upcoming |
| `topRatedMovies()` | Paging Top Rated |
| `getMovieDetail(id)` | Detail lengkap |
| `movieReviews(id)` | Paging review |
| `observeFavorites()` | Flow favorit |
| `toggleFavorite(movie)` | Simpan/hapus |

### Paging 3

```kotlin
PagingConfig(pageSize = 20, enablePlaceholders = false)
```

| Parameter | Nilai |
|-----------|-------|
| `pageSize` | 20 item per request |
| `initialLoadSize` | ~60 (default, 3 halaman) |
| `prefetchDistance` | 20 |

### Room Database

- **File:** `moviemania.db`, versi 1
- **Entity:** `FavoriteEntity` (movieId, title, posterPath, voteAverage, savedAt)
- **DAO:** observeAll, isFavorite, insert, delete

```mermaid
flowchart LR
    A[Tap hati] --> B[ViewModel] --> C[Repository]
    C --> D{Favorit?}
    D -->|Ya| E[delete]
    D -->|Tidak| F[insert]
    E --> G[Room]
    F --> G
    G --> H[FavoritesFragment]
```

---

## UI, Tema & Komponen

### Prinsip UI

Material 3, ViewBinding, ConstraintLayout/LinearLayout, edge-to-edge di MainActivity.

### Tema

| Mode | Default |
|------|---------|
| Light | ✅ |
| Dark | |
| System | |

Warna brand: `movie_red` (#E50914), `rating_star_yellow` (#FFC107).

### Komponen Penting

- **Rating** — ikon `baseline_grade_24` kuning + `formatRating()`
- **Genre** — `genreLabel()` max 3 genre
- **Glide** — `loadPosterRounded()`, `loadBackdrop()`, `clearImageLoad()`
- **Trailer** — thumbnail YouTube + ikon `baseline_play_circle_24`
- **Bottom nav** — Material baseline icons (`baseline_home_24`, `baseline_favorite_24`, `baseline_settings_24`), active indicator dimatikan

### Adapter

| Adapter | Data |
|-------|------|
| `HomeHeaderAdapter` | Banner + upcoming |
| `TopRatedAdapter` | Paging + genre |
| `ReviewAdapter` | Paging review |
| `FavoriteAdapter` | Room entity |
| `FooterLoadStateAdapter` | Loading/error footer |

### Ikon

Ikon UI memakai **Material Design Icons** (baseline 24dp) di `res/drawable/` — bukan vector custom.

### Komentar Kode

Komentar ada di file kunci saja (`MovieRepository`, `TmdbPagingSource`, sebagian `Extensions.kt`), tidak di setiap fungsi.

---

## Panduan Pengembangan

### Konvensi Kode

| Aspek | Konvensi |
|-------|----------|
| Bahasa | Kotlin |
| UI | XML + ViewBinding |
| Arsitektur | MVVM |
| Async | Coroutines + Flow |
| DI | Koin |
| Layout | ConstraintLayout / LinearLayout |

### Menambah Endpoint API

1. Tambah di `TmdbApi.kt`
2. Tambah method di `MovieRepository.kt` (pakai `TmdbPagingSource` jika paging)
3. Buat ViewModel + Fragment, daftar di Koin & nav graph

### Menambah Layar Baru

- Layout XML → Fragment + ViewModel → `nav_graph.xml` → Koin → bottom nav visibility

### Troubleshooting

| Masalah | Solusi |
|---------|--------|
| Build gagal API key | Tambah `TMDB_API_KEY` di `local.properties` |
| Gambar tidak muncul | Cek internet & `poster_path` |
| Trailer kosong | Film mungkin tidak punya video YouTube |
| Scroll tidak load lagi | Cek `totalPages` & Logcat HTTP |
| Genre "—" | Cek `genreMap()` & API key |
| Koin error | Sesuaikan `parametersOf` dengan `viewModelModule` |

### Testing Manual

| Skenario | Expected |
|----------|----------|
| Tanpa internet | Error + retry |
| Pull-to-refresh | Banner baru, data refresh |
| Scroll Top Rated | +20 item per halaman |
| Tap hati | Simpan/hapus favorit |
| Ganti tema | UI berubah langsung |
| Tap trailer | Buka YouTube |

### Git & Keamanan

- ❌ Jangan commit `local.properties` (berisi API key)
- ❌ Jangan commit `app/build/`

### Referensi

- [TMDB API Docs](https://developer.themoviedb.org/docs)
- [Android Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview)
- [Koin Android](https://insert-koin.io/docs/reference/koin-android/get-instances/)
- [Glide](https://bumptech.github.io/glide/)
- [Room](https://developer.android.com/training/data-storage/room)
