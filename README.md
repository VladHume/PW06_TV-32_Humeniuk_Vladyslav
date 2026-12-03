# Розрахунково-графічна робота · Варіант 4

Гуменюк Владислав Васильович, ТВ-32.

**Навчальний Android-застосунок радіаційного моніторингу**

Предметна галузь: атомна електростанція з радіаційним моніторингом. Пости й радіаційні показники вигадані. Акселерометр телефону вимірює прискорення, а не радіацію.

РГР продовжує шосту практичну. За замовчуванням rgr=true встановлює applicationId ua.kpi.radmonitor.rgr. Параметр `practical=6` відкриває всі екрани; applicationId практичної `ua.kpi.radmonitor.pw6` використовується лише за `rgr=false`. Функції попередніх робіт зберігаються. Код поділено на пакети `ui`, `viewmodel`, `data`, `domain` і `device`. Екрани розташовані у `ui/Screens.kt`, точка входу — `MainActivity.kt`.

## Запуск

Потрібні JDK 17, Android SDK Platform 35, Build Tools 36.0.0. Мінімальна версія Android: 7.0/API 24; targetSdk 34, compileSdk 35. Відкрийте корінь проєкту в Android Studio. Створіть локальний `local.properties` із `sdk.dir=/ваш/шлях/до/sdk` або використайте ANDROID_HOME.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
```

Облікові записи навчального API: `operator@demo.ua` та `viewer@demo.ua`, пароль обох `Demo12345`. Реєстрація створює тимчасового спостерігача в пам’яті mock API. Room зберігає вимірювання між запусками. Для підключення локального HTTP-сервера див. [сценарій демонстрації](docs/DEMO.md).

## Матеріали

- `report/` — звіт Word за шаблоном викладача.
- `evidence/` — фактичні знімки застосунку з емулятора.
- `verification/` — результати перевірок і збірки.
- `docs/REQUIREMENTS.md` — відповідність вимог коду.
- `docs/AUDIT.md` — повторна перевірка всіх занять та обмеження.
- `docs/DEFENSE.md` — пояснення коду, сценарії демонстрації й можливі питання захисту.
- `docs/DEMO.md` — порядок демонстрації.
- `docs/RELEASE.md` — збірка, підпис і підготовка публікації.

Debug APK РГР входить до локального комплекту матеріалів. У Git зберігаються вихідний код, звіт і докази перевірки. Ключі підпису не входять до репозиторію. Версію РГР описано в [docs/RGR.md](docs/RGR.md). Актуальні результати містяться у verification/rgr/. Репозиторій публічний.

Додатково: `./gradlew -Pcoverage=true testDebugUnitTest coverageReport` генерує JaCoCo; `./gradlew -PwithFlavors=true assembleDemoDebug` демонструє product flavor. CI міститься як неактивований шаблон у `docs/ci/`.

## Джерело завдання

PW_06 RPZMP.pdf, матеріал курсу КПІ, 2026. Репозиторій: https://github.com/VladHume/PW06_TV-32_Humeniuk_Vladyslav
