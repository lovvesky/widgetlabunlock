# Widget Lab VIP Unlock

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Android](https://img.shields.io/badge/Android-7.0%2B-green.svg)](https://developer.android.com)
[![LSPosed](https://img.shields.io/badge/LSPosed-Compatible-blue.svg)](https://github.com/LSPosed/LSPosed)

LSPosed-модуль для разблокировки VIP/Premium в приложении **Widget Lab** (`io.iftech.android.box`).

## 🌍 Языки

- [Русский](#русский)
- [English](#english)

---

## Русский

### Возможности

Модуль хукает 5 ключевых методов для разблокировки премиума:

| # | Класс | Метод | Что делает |
|---|-------|-------|------------|
| 1 | `io.iftech.android.box.data.User` | `isVip()` | Всегда возвращает `true` |
| 2 | `io.iftech.android.box.data.User` | `getVipExpiredAt()` | Возвращает 2100 год (бессрочный VIP) |
| 3 | `p346o0O0oO0.OooO0o` (UserManager) | `OooO0o(User)` | При сохранении юзера форсит `isVip=true` + даты VIP |
| 4 | `p348o0O0oO0o.AbstractC3682OoooO0` (MMKV wrapper) | `OooOO0(Object, String)` | Для ключа `key_user_wechat_is_login` возвращает `true` |
| 5 | `p346o0O0oO0.OooO0o` (UserManager) | `OooO0OO()` | Если юзера нет — создаёт фейкового VIP-пользователя |

### Требования

- Android 7.0+ (API 24+)
- Root-доступ (Magisk / Kitsune)
- Установленный **LSPosed** (Zygisk или Riru)

### Установка

1. **Собери APK**:
   ```bash
   cd lsposed-module
   ./gradlew assembleDebug
   ```
   Или открой в Android Studio и нажми **Build > Build Bundle(s)/APK(s)**.

2. **Установи на устройство**:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Включи в LSPosed**:
   - Открой **LSPosed Manager** → Модули
   - Включи **Widget Lab VIP Unlock**
   - В scope выбери **Widget Lab** (`io.iftech.android.box`)
   - Перезагрузи устройство (или принудительно останови приложение)

4. **Открой Widget Lab** — премиум должен быть активен.

### Структура проекта

```
lsposed-module/
├── README.md                 # Этот файл
├── settings.gradle           # Настройки Gradle
└── app/
    ├── build.gradle          # Конфигурация сборки
    └── src/main/
        ├── AndroidManifest.xml
        └── java/io/iftech/unlock/
            └── VipUnlockModule.java   # Основной код модуля
```

### Примечания

- Имена методов (`OooO0o`, `OooOO0` и т.д.) — обфусцированные из JADX-декомпиляции. Если приложение обновится и обфускация изменится,可能需要 обновить имена методов.
- Модуль работает на **клиенте** — не трогает серверную часть. Даже если сервер вернёт `isVip: false`, модуль перехватит это локально.
- Протестировано с Widget Lab версии 1.27.35 (оболочка Legu 4.6.2.2).

### Лицензия

MIT License — используй и modify на здоровье.

---

## English

### Features

This module hooks 5 key methods to unlock premium:

| # | Class | Method | What it does |
|---|-------|--------|--------------|
| 1 | `io.iftech.android.box.data.User` | `isVip()` | Always returns `true` |
| 2 | `io.iftech.android.box.data.User` | `getVipExpiredAt()` | Returns year 2100 (permanent VIP) |
| 3 | `p346o0O0oO0.OooO0o` (UserManager) | `OooO0o(User)` | Forces `isVip=true` + VIP dates on user save |
| 4 | `p348o0O0oO0o.AbstractC3682OoooO0` (MMKV wrapper) | `OooOO0(Object, String)` | Returns `true` for `key_user_wechat_is_login` |
| 5 | `p346o0O0oO0.OooO0o` (UserManager) | `OooO0OO()` | Creates fake VIP user if none exists |

### Requirements

- Android 7.0+ (API 24+)
- Root access (Magisk / Kitsune)
- **LSPosed** installed (Zygisk or Riru)

### Installation

1. **Build the APK**:
   ```bash
   cd lsposed-module
   ./gradlew assembleDebug
   ```
   Or open in Android Studio and click **Build > Build Bundle(s)/APK(s)**.

2. **Install on device**:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Enable in LSPosed**:
   - Open **LSPosed Manager** → Modules
   - Enable **Widget Lab VIP Unlock**
   - In scope, select **Widget Lab** (`io.iftech.android.box`)
   - Reboot device (or force stop the app)

4. **Open Widget Lab** — premium should be unlocked.

### Project Structure

```
lsposed-module/
├── README.md                 # This file
├── settings.gradle           # Gradle settings
└── app/
    ├── build.gradle          # Build configuration
    └── src/main/
        ├── AndroidManifest.xml
        └── java/io/iftech/unlock/
            └── VipUnlockModule.java   # Main module code
```

### Notes

- Method names (`OooO0o`, `OooOO0`, etc.) are obfuscated from JADX decompilation. If the app updates and obfuscation changes, you may need to update method names.
- The module works on the **client side** only — it doesn't modify server responses. Even if the server returns `isVip: false`, the module intercepts it locally.
- Tested with Widget Lab version 1.27.35 (Legu 4.6.2.2 shell).

### License

MIT License — feel free to use and modify.

---

## Screenshots

*Add screenshots of the module in action here*

| Before | After |
|--------|-------|
| ![Before](screenshots/before.png) | ![After](screenshots/after.png) |

## Contributing

Pull requests welcome! For major changes, please open an issue first.

## Acknowledgments

- Decompiled with [JADX](https://github.com/skylot/jadx)
- Memory dump technique inspired by [frida-dexdump](https://github.com/luigiplr/frida-dexdump)
- Built for [LSPosed](https://github.com/LSPosed/LSPosed)