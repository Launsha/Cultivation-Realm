# Ranah Kultivasi

Android app (Kotlin & Jetpack Compose) rewritten from the original web app *Tangga Ranah Kultivasi*.

## Features
- Browse cultivation realms for *Battle Through the Heavens*, *Perfect World*, and *Martial Peak* (loaded from local JSON assets in `app/src/main/assets/`).
- Four switchable layouts: **Tangga** (stepped ladder), **Daftar** (compact list), **Kartu** (2-column grid), and **Garis waktu** (vertical timeline).
- Sort direction toggle (lowest first or highest first) and expandable realm detail cards (stage, traits, aliases, notes).
- Live cross-title search across names, Han characters, aliases, traits, notes, stages, and groups with highlighted matches and jump-to-realm scroll.
- Display settings bottom sheet persisted locally via SharedPreferences: theme mode (Light/Dark/System), 4 color palettes (Kabut, Lumut, Anggur, Batu), accent source, font size (14–22), font family (Standar/Marcellus + Source Sans 3, Serif, System), density, corner radius, ladder indent slider, and content visibility toggles.
