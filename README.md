# Museum XR Guide

Android XR-гид, который распознаёт музейные экспонаты, запускает аудио-рассказ и показывает историческую справку поверх живого видеопотока. Основа — Kotlin, Jetpack Compose и CameraX с ML Kit для on-device классификации.

## Основные возможности
- **XR-поток**: полноэкранная камера с полупрозрачными слоями для подсказок.
- **Распознавание экспонатов**: ML Kit Image Labeling связывает фреймы с карточками экспонатов.
- **Аудио сопровождение**: готовый wav-трек для «Царь-колокола» + fallback на TTS для остальных объектов.
- **Историческая справка**: карточка с фактами, тегами и локацией, состояние обновляется через `XRGuideViewModel`.
- **Контроль разрешений**: вежливый флоу запроса камеры + быстрый переход в настройки.

## Стек
- Kotlin 1.9 / AGP 8.5.2 / Gradle 8.5
- Jetpack Compose (Material 3, `collectAsStateWithLifecycle`)
- CameraX (`Preview`, `ImageAnalysis`)
- Google ML Kit `image-labeling`
- TextToSpeech + MediaPlayer для озвучки

## Структура
```
museum-xr-guide-app/
  app/
    src/main/java/com/museum/xrguide/
      XRGuideViewModel.kt         // управление состоянием и аудио
      camera/ExhibitRecognizer.kt // ML Kit + CameraX анализ
      data/                       // Exhibit + репозиторий
      audio/NarrationEngine.kt    // TTS/MediaPlayer гибрид
      ui/                         // Compose-экраны, overlay
    src/main/res                  // темы, иконки, raw-аудио
  gradle/                         // wrapper 8.5
```

## Как запустить
1. Откройте директорию `museum-xr-guide-app` в Android Studio Giraffe+.
2. Дождитесь синхронизации Gradle (internet требуется только впервые).
3. Подключите устройство/эмулятор с поддержкой CameraX (API 26+).
4. Запустите конфигурацию **app**.
5. После выдачи доступа к камере наведите устройство на экспонат или распечатку — при распознавании карточка обновится и запустится рассказ.

### Сборка через CLI
```
cd museum-xr-guide-app
./gradlew assembleDebug
```
APK появится в `app/build/outputs/apk/debug/`.

## Как расширять
- Добавляйте записи в `ExhibitRepository`, указав ключевые слова и `audioRes` (скопируйте wav/mp3 в `res/raw`).
- Хотите собственную модель? Подключите `image-labeling-custom` и замените `ExhibitRecognizer`.
- Для AR-оверлеев поверх сцены можно интегрировать Sceneform/ARCore Session в `XRScene` — Compose UI уже построен поверх камеры.

## Демо-данные
| ID             | Локация             | Audio |
|----------------|---------------------|-------|
| `tsar_bell`    | Кремль, Ивановская  | wav   |
| `faberge_coronation` | Оружейная палата | TTS   |
| `lunokhod`     | ВДНХ, пав. №34      | TTS   |

Готово к дообучению под конкретный музей/экспозицию.
