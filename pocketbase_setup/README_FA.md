# راه‌اندازی سریع FastMarket و PocketBase

## ساخت APK در حدود ۳ دقیقه با GitHub Actions

1. فایل ZIP را Extract کنید و پوشهٔ محتوی `.github` و `FastMarket/` را در یک مخزن GitHub قرار دهید. نام مخزن دلخواه است؛ هر دو مسیر باید در ریشهٔ مخزن باشند.
2. تغییرات را Push کنید: `git add . && git commit -m "Add FastMarket starter" && git push`.
3. در GitHub به تب **Actions** بروید و گردش‌کار **Build FastMarket APK** را باز کنید. با Push خودکار اجرا می‌شود؛ برای اجرای دستی **Run workflow** را بزنید.
4. پس از موفقیت، artifact با نام `fastmarket-debug-apk` را از همان اجرای Workflow دانلود و از حالت فشرده خارج کنید. فایل خروجی `app-debug.apk` است.

نیاز محلی: JDK 17 و اتصال اینترنت برای دریافت Gradle و وابستگی‌های Android. از ریشهٔ مخزن:

```sh
cd FastMarket
./gradlew assembleDebug
```

در ویندوز: `cd FastMarket` سپس `gradlew.bat assembleDebug`. Wrapper نسخهٔ Gradle 8.2 را دریافت می‌کند. خروجی در `FastMarket/app/build/outputs/apk/debug/app-debug.apk` قرار می‌گیرد.

## PocketBase محلی و ورود Schema

1. PocketBase را از سایت رسمی دریافت و اجرا کنید (این مخزن فایل اجرایی PocketBase را به‌دلیل وابستگی به سیستم‌عامل بسته‌بندی نمی‌کند):

```sh
./pocketbase serve --http=0.0.0.0:8090
```

در اجرای نخست، پنل مدیریتی `http://127.0.0.1:8090/_/` را باز کنید و superuser بسازید. در ترمینال دوم، از ریشهٔ مخزن دستور زیر را اجرا کنید؛ مقادیر نمونه را با اطلاعات خود جایگزین کنید:

```sh
cd pocketbase_setup
PB_URL=http://127.0.0.1:8090 PB_ADMIN_EMAIL=admin@example.com PB_ADMIN_PASSWORD='your-own-admin-password' python3 import_schema.py
```

در PowerShell متغیرها را جداگانه با `$env:PB_URL=...`، `$env:PB_ADMIN_EMAIL=...` و `$env:PB_ADMIN_PASSWORD=...` تنظیم و سپس `python import_schema.py` اجرا کنید. اسکریپت از API ادمین PocketBase استفاده می‌کند و سه کالکشن `users`، `products` و `group_locks` را از `pb_schema.json` می‌سازد/به‌روزرسانی می‌کند. ورود فقط برای سرور محلی/قابل‌اعتماد است؛ رمز ادمین را commit نکنید. دسترسی قواعد کالکشن‌ها بسته است افتراضاً؛ پیش از انتشار، authentication و قواعد دسترسی مناسب را تعریف کنید.

## پشتیبان‌گیری خودکار

داده‌ها به‌صورت پیش‌فرض در پوشهٔ `pb_data/` کنار فایل اجرایی ذخیره می‌شوند. PocketBase CLI پشتیبان‌گیری زمان‌بندی‌شدهٔ داخلی دارد. برای نمونه، با توقف کوتاه سرویس در cron روزانه یک نسخه از داده‌ها بسازید:

```cron
15 2 * * * cd /مسیر/سرور && tar -czf /مسیر/امن/backup/pb_data-$(date +\%F).tar.gz pb_data
```

پوشهٔ مقصد را محدود و خارج از web root نگه دارید؛ چرخش نسخه‌های قدیمی، رمزنگاری و کپی خارج از دستگاه را هم تنظیم کنید. بازیابی: سرویس را متوقف، نسخهٔ آرشیو را به پوشهٔ داده برگردانید و دوباره اجرا کنید. دادهٔ پشتیبان را در Git قرار ندهید.

## نکات اتصال برنامه

برنامه Android فعلی یک نمایشی آفلاین است و مدل‌های Kotlin برای API آماده‌اند؛ URL سرور هنوز تنظیم نشده است. شبیه‌ساز Android برای دسترسی به PocketBase روی میزبان معمولاً از `http://10.0.2.2:8090` استفاده می‌کند. روی دستگاه واقعی IP شبکهٔ سرور لازم است. برای انتشار، HTTPS، احراز هویت کاربران و API client واقعی را اضافه کنید؛ اطلاعات superuser هرگز نباید داخل APK قرار گیرد.
