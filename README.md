# ShelfLife

**ShelfLife** is a smart pantry and food expiration tracker built with Jetpack Compose, CameraX + ML Kit OCR, Room, and WorkManager. It helps you track what's in your pantry, scans expiry dates with your camera, suggests recipes for expiring ingredients, and monitors food waste with analytics.

## Features

- **Camera Expiry Date Scanner** — Point your camera at any food item and ML Kit OCR extracts the expiry date automatically
- **Smart Pantry Dashboard** — See what's fresh, expiring, or expired at a glance with color-coded status indicators
- **Recipe Suggestions** — Auto-suggests recipes from TheMealDB based on your expiring ingredients
- **Food Waste Analytics** — Track money lost and items wasted by category with animated progress bars and charts
- **Shopping List** — Add items you need, check them off while shopping, auto-clear completed
- **Smart Notifications** — WorkManager checks twice daily and alerts you before items expire
- **Offline-First** — Room database stores everything locally; works without internet
- **Material Design 3** — Dynamic color theming, beautiful animations, and modern Compose UI

## Tech Stack

| Layer | Technology |
|-------|------------|
| **UI** | Jetpack Compose, Material 3, Navigation Compose, Accompanist Permissions |
| **Database** | Room with Flow, KSP codegen |
| **Camera** | CameraX Preview + ImageAnalysis + ImageCapture |
| **ML/OCR** | ML Kit Text Recognition v2 |
| **Background** | WorkManager (periodic expiry checks) |
| **Networking** | Retrofit + Gson + OkHttp (TheMealDB API) |
| **Images** | Coil Compose |
| **Charts** | MPAndroidChart + custom Canvas |
| **Notifications** | NotificationCompat with channels |

## Screens

| Screen | Description |
|--------|-------------|
| **Home** | Dashboard with stat cards, quick actions, expiring items, recently added |
| **Pantry** | Full pantry list with filter chips (All/Fresh/Expiring/Expired) |
| **Scanner** | Live camera preview with ML Kit OCR overlay for expiry date extraction |
| **Add Item** | Manual entry with date picker, category dropdown, quantity |
| **Recipes** | Auto-suggests recipes based on expiring pantry items |
| **Recipe Detail** | Full recipe with image, ingredients list, instructions |
| **Stats** | Waste analytics dashboard with category breakdowns and progress goals |
| **Shopping** | Shopping list with checkboxes, add dialog, clear completed |

## Architecture

```
com.kevin.shelflife/
  data/
    local/           — Room DAOs, Database, TypeConverters
    model/           — PantryItem, ShoppingListItem, Recipe, WasteLog
    api/             — Retrofit service for TheMealDB
    repository/      — PantryRepository, RecipeRepository
  ml/
    ExpiryDateScanner.kt  — ML Kit OCR wrapper with date regex extraction
  notifications/
    NotificationHelper.kt — Notification builder
    ExpiryCheckWorker.kt  — WorkManager periodic worker
    BootReceiver.kt       — Reschedule worker on reboot
  ui/
    theme/           — Color, Type, Theme (Material 3 + dynamic color)
    components/      — Reusable Compose components (PantryCard, StatCard, AnimatedCounter)
    screens/         — All 8 screens
    viewmodel/       — PantryViewModel, RecipeViewModel, StatsViewModel
  MainActivity.kt    — Navigation host with bottom bar + FAB
  ShelfLifeApplication.kt — Notification channel setup
```

## Setup

1. Clone the repository
2. Open in Android Studio Hedgehog or later
3. Sync Gradle (File → Sync Project with Gradle Files)
4. Build and run on a device (camera features require physical device)

**Permissions needed:** Camera, Notifications, Post Notifications (Android 13+)

## Why This App Stands Out

- **Real ML integration** — Camera + OCR is genuinely useful, not just a demo
- **Complete offline architecture** — Room + WorkManager + notifications
- **Beautiful Compose UI** — Animations, dynamic colors, staggered lists, custom progress bars
- **Solves a real problem** — The average household wastes $1,600/year in food
- **Free recipe API** — No API key required (TheMealDB)

## Future Ideas

- Barcode scanning for automatic product lookup
- Meal planning calendar
- Price tracking per item
- Export waste report as PDF
- Widget for home screen
