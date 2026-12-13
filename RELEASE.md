# راهنمای ساخت نسخه‌ی Release (امضاشده)

نسخه‌ی Debug برای تست کافی است؛ برای انتشار در گوشه‌ها یا بازار باید APK امضاشده (Release) ساخته شود. FileNest از نسخه‌سازی معنایی `MAJOR.MINOR.PATCH` استفاده می‌کند.

## قالب نسخه

- `1.0.0` → `VERSION_NAME=1.0.0` و `VERSION_CODE=10000`
- `1.0.1` → رفع اشکال کوچک؛ `VERSION_CODE=10001`
- `1.1.0` → قابلیت جدید؛ `VERSION_CODE=10100`
- `2.0.0` → تغییر ناسازگار؛ `VERSION_CODE=20000`

فرمول `versionCode`:

```text
MAJOR * 10000 + MINOR * 100 + PATCH
```

## ۱) ساخت Keystore

با Java (keytool) یک فایل کلید بساز:

```bash
keytool -genkeypair -v \
  -keystore filenest.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias filenest
```

رمز فروشگاه (`store password`) و رمز کلید (`key password`) را در جای امن نگه دار.

## ۲) ساخت APK محلی (اختیاری)

1. فایل `app/keystore.properties.template` را به `keystore.properties` در ریشه‌ی پروژه کپی کن و مقادیر واقعی را پر کن:

```properties
storeFile=signing/filenest.jks
storePassword=...
keyAlias=filenest
keyPassword=...
```

2. خروجی:

```bash
gradle assembleRelease
```

خروجی در `app/build/outputs/apk/release/` است.

## ۳) ساخت خودکار Release روی گیت‌هاب

1. در ریپو: Settings → Secrets and variables → Actions → New repository secret، این چهار مورد را بساز:
   - `KEYSTORE_BASE64`: خروجی `base64 -w0 filenest.jks` (در ویندوز: `certutil -encode`)
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS` (`filenest`)
   - `KEY_PASSWORD`
2. نسخه‌ی جدید را با تگ معنایی بساز و push کن:

```bash
git tag v1.0.0
git push origin v1.0.0
```

3. زبانه‌ی Actions → «Build Release APK» اجرا می‌شود. Workflow مقدار `VERSION_NAME` را از تگ می‌خواند و `VERSION_CODE` را می‌سازد؛ سپس Artifact `filenest-release-apk` آماده می‌شود.

> بدون Secretها هم `assembleRelease` یک APK بدون‌امضا برای تست می‌سازد؛ ولی برای نصب دائمی و انتشار باید امضا شود.
