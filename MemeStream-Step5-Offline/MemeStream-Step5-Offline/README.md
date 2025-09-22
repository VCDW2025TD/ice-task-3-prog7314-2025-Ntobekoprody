
# MemeStream – Step 5: Offline Mode + RoomDB

Offline-first Android app sample that:
- Caches memes locally with **Room**.
- Syncs with server when online.
- Uses **WorkManager** for periodic background sync.
- Simple **Jetpack Compose** UI.
- Retrofit + Moshi for networking.

## How to run
1. Open this folder in **Android Studio** (Hedgehog+).
2. Set your API base URL in `data/remote/ApiService.kt` (`BASE_URL`).  
   Endpoints expected:
   - `GET /memes` -> returns `List<Meme>`
   - `POST /memes` -> accepts a `Meme` and returns the created `Meme`
3. Sync Gradle and run on device/emulator with internet.
4. Tap **Refresh** to pull from server. Create local memes programmatically via `MemeViewModel.addLocalMeme(...)` (hook this to a UI later if needed).
5. When offline:
   - The list continues to show cached memes.
   - New memes created are marked **pending** and will upload when the device goes online.
6. Background sync:
   - Scheduled every 15 minutes when network is available.
   - Also triggered immediately when connectivity returns.

## Files to note
- `data/local/` – Room DB (Entity/DAO/Database)
- `data/remote/` – Retrofit API + NetworkMonitor
- `data/repository/` – Repository: single source of truth (DB + Network + Sync)
- `worker/SyncWorker.kt` – WorkManager job that calls repository sync
- `MemeStreamApp.kt` – Enqueues periodic work on app start
- `MainActivity.kt` – Compose UI showing cached data

## Optional: One-off Sync Trigger
From anywhere in the app, enqueue a one-off `SyncWorker` if you want explicit sync (e.g., after user logs in).

## Notes
- Replace `BASE_URL` with your Step 1 backend (Render/Railway/Firebase Functions). 
- You can extend the model to include likes/comments.
- For conflict resolution, server is treated as source of truth in this sample.
