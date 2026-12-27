# weather-android

Application Android native (Kotlin + Jetpack Compose) qui affiche la météo en temps réel et vous alerte en cas de pluie prévue dans la journée.

## Fonctionnalités

- Affichage de la météo actuelle (température, conditions)
- Prévisions horaires avec probabilité de précipitations
- Bandeau d'alerte visuelle en cas de pluie prévue (probabilité ≥ 50 %)
- Notification locale programmée via WorkManager (toutes les 15 min)
- **Widget d'écran d'accueil** (AppWidget) avec météo et alerte pluie
- API météo gratuite : [Open-Meteo](https://open-meteo.com/) (aucune clé API requise)

## Stack technique

- **Langage** : Kotlin
- **UI** : Jetpack Compose (Material 3)
- **Réseau** : HttpURLConnection + kotlinx-serialization
- **Notifications** : WorkManager + NotificationManager
- **Min SDK** : 26 (Android 8.0)
- **Target SDK** : 34 (Android 14)

## Structure du projet

```
app/src/main/java/com/tistebap/weather/
├── MainActivity.kt              # Point d'entrée, orchestration
├── data/
│   ├── WeatherRepository.kt     # Appels API Open-Meteo
│   └── models/
│       └── WeatherModels.kt     # Modèles de données (DTO + UI state)
├── location/
│   └── LocationHelper.kt        # Géolocalisation GPS
├── notification/
│   └── RainAlertWorker.kt       # Worker WorkManager pour l'alerte pluie
├── ui/
│   ├── WeatherScreen.kt         # Écran météo Compose
│   ├── WeatherViewModel.kt      # ViewModel (StateFlow)
│   └── theme/                   # Thème Material 3
├── widget/
│   └── WeatherWidgetProvider.kt # Widget écran d'accueil (AppWidget)
└── res/values/                  # Strings, themes
```

## Build

Ouvrez le projet dans **Android Studio** (Ladybug ou plus récent). Android Studio générera le wrapper Gradle automatiquement.

Ou en ligne de commande, après avoir installé Gradle :

```bash
gradle wrapper
./gradlew assembleDebug
```

## Personnalisation

Pour changer la ville par défaut, modifiez les coordonnées dans `MainActivity.kt` :

```kotlin
val state = repository.getForecast(
    latitude = 48.8566,   // Paris
    longitude = 2.3522
)
```

Le seuil d'alerte pluie (actuellement 50 %) est défini dans `WeatherRepository.kt`, méthode `mapToUiState`.
