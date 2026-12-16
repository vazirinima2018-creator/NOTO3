# NOTO (نوتو) — Android 1.3.0 (versionCode 130)

Idea Creator, UI/UX Designer & Builder: **Nima Vaziri**  
ایده، طراحی و ساخت: **Nima Vaziri**

Package: `com.nimavaziri.noto` (`com.nimavaziri.noto.offline` for the strict offline flavor)

## What's New in 1.3.0
- **AI Hub (`مرکز هوش مصنوعی`):** Added under **More** with direct external-browser links (`ACTION_VIEW`) to ChatGPT, Gemini, Claude, and Perplexity — zero WebView, zero AI API, zero data transmission.
- **Podcast / Castbox:** Primary button opens `https://castbox.fm/` (`R.string.castbox_official_url`) in the external browser in **both** `offline` and `online` flavors, while preserving the existing RSS functionality.
- **Database Schema:** Unchanged (`version = 2`, `MIGRATION_1_2` preserved).
- **Offline Privacy:** Zero `INTERNET` permission in the `offline` flavor.
- **GitHub Actions:** Added `.github/workflows/build-apk.yml` to build 64-bit (`arm64-v8a`) and 32-bit (`armeabi-v7a`) APKs automatically.

## مهم: فایل‌های باینری قبل از بیلد (فقط برای ZIP کامل)
اگر از **بسته‌ی کامل سورس (`NOTO-1.3.0-android-source.zip`)** استفاده می‌کنید و هنگام دانلود فونت‌ها را انتخاب نکرده‌اید، حتماً این پوشه را از پروژه‌ی قبلی کامپیوترتان کپی کنید:
- **الزامی:** ۴ فایل فونت وزیرمتن داخل `app/src/main/res/font/`:
  - `vazirmatn_regular.ttf`
  - `vazirmatn_medium.ttf`
  - `vazirmatn_semibold.ttf`
  - `vazirmatn_bold.ttf`
- **اختیاری:** پوشه‌های `app/schemas/`، آیکون‌های PNG داخل `app/src/main/res/mipmap-*/` (به‌دلیل `minSdk = 26` آیکون‌های وکتور `mipmap-anydpi-v26` موجودند) و `gradlew` / `gradlew.bat` / `gradle/wrapper/` (برای GitHub Actions لازم نیستند چون Gradle 8.11.1 خودکار نصب می‌شود).

> اگر از **بسته‌ی آپدیت (`NOTO-1.3.0-patch-only.zip`)** استفاده می‌کنید، فقط آن را مستقیم داخل پوشه‌ی قبلی پروژه **Extract** کنید و گزینه‌ی **Replace** را بزنید تا فونت‌ها و فایل‌های باینری دست‌نخورده بمانند.

## ساخت APK ۶۴ بیت و ۳۲ بیت در GitHub Actions
1. محتویات داخل این پوشه (طوری که `app/`، `settings.gradle.kts` و `.github/` مستقیم در ریشه‌ی مخزن باشند) را در مخزن گیت‌هاب آپلود کنید.
2. وارد تب **Actions** شوید ← **`Build NOTO APK (64-bit & 32-bit)`** ← **`Run workflow`**.
3. پس از اتمام بیلد، فایل‌های `.apk` ۶۴ بیت و ۳۲ بیت را از بخش **Releases** (لینک مستقیم بدون زیپ) یا **Artifacts** دانلود کنید.
