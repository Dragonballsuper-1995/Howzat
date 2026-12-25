# Howzat 🏏

A **Material 3 Expressive × Liquid Glass** (`m3e × LG`) Android app for tracking cricket matches, live scores, ball-by-ball commentary, momentum charts, and team squads — paired with **scrollable Jetpack Glance home screen widgets**.

## Features

- **Liquid Glass + Material 3 Expressive UI**: Custom tiered `Modifier.liquidGlass(...)` engine inspired by [`Rahkeen/MaterialGlass`](https://github.com/Rahkeen/MaterialGlass) using an AGSL `RuntimeShader` (API 33+) with beveled SDF normals, edge refraction sheen, Fresnel rim lift, and automatic fallbacks for API 26–32.
- **Stadium Night & Frosted Daylight**: System-adaptive dark and light themes with manual toggle and animated ambient stadium mesh backdrop.
- **Signature Animations & Micro-Interactions**:
  - Rolling digit **odometer score counters** (`OdometerScoreText`)
  - **`FOUR` / `SIX` / `WICKET` glass pulse bursts** with haptic feedback
  - Custom vector **spinning cricket ball** pull-to-refresh indicator
  - Interactive 3D-tilting hero live match card (`GlassTiltCard`)
  - Connected droplet segmented filters (`GlassButtonGroup`) & floating pill toolbar (`GlassFloatingToolbar`)
  - Animated `Canvas` **Momentum Worm Chart** with wicket markers
- **Hybrid Data Layer**: Works out of the box with a realistic `LiveMatchSimulator` (ticking every 4s across International & T20 franchise matches) plus a pluggable `CricketApiAdapter` for optional API keys.
- **Scrollable Home Screen Widgets (Jetpack Glance)**: Resizable `4×2` & `4×4+` scrollable `LazyColumn` displaying all matches with **`All` / `Live` / `Favs`** filter pills, one-tap refresh, 15-minute `WorkManager` background sync, and instant deep-linking to Match Detail.

## Download

Grab the latest pre-built debug APK from the [Releases](../../releases) tab.

## Build from Source

```bash
gradle :app:testDebugUnitTest :app:assembleDebug
```
