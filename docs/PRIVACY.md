# Privacy policy — draft for publication

**Application:** صلوات‌شمار / Salavat Counter  
**Developer:** Amiraligrr  
**Contact:** https://github.com/amiraligrr

## English

Salavat Counter works offline and does not require an account. Your dhikr counts, sessions, goals
and settings are stored locally on your device. Signing in with ARION is optional; the app is
fully usable as a guest.

### ARION integration

To record daily app opens and how features are used, this build connects to ARION
(`https://arion.amiraligrr.ir`). ARION receives:

- an anonymous installation identifier and app/session identifiers;
- app version, SDK version, platform, OS version, device model and locale;
- events such as app opens, session start/end and duration, screen views, counter increments,
  session resets, selected settings/theme/language, dhikr/goal/history actions, premium purchase
  status (without payment details or purchase tokens), and optional ARION login/profile events;
- a schema-validated summary record of finished counting sessions (localized dhikr name, count,
  target, completion, counter mode and duration).

ARION does **not** receive your backup files, export files, payment card details, ARION password
or OTP. These logs are used for usage analytics, reliability and support of the app. The counter
works fully without signing in and without a network connection; events queue locally and upload
when connectivity returns.

### Login with ARION (optional)

If you choose to sign in, the official ARION SDK opens an in-app browser for OAuth 2.0
Authorization Code + PKCE S256. Salavat Counter never sees or stores your ARION phone number or
password. After sign-in the app receives basic profile fields (such as display name, username and
avatar) and links this installation to your ARION account. Tokens are stored in app-private
storage and are revoked when you sign out. No phone number or extra personal details are shown
in the profile card.

### Data stored on your device

Counting sessions, daily totals, goals, custom Dhikr, selected preferences and Premium entitlement
state are stored locally on your device. You can remove counting data from Settings at any time.
A JSON backup or CSV history export is created only when you explicitly choose it, through
Android's system document picker. Android automatic cloud backup is disabled
(`android:allowBackup="false"`). Manual backups are files you control and exclude the Premium
entitlement.

### Store billing

When in-app billing is enabled, purchases are processed by Myket or Cafe Bazaar. The app receives
the product information and verified purchase state needed to unlock Premium. Payment card
information is handled by the store and never reaches the app. No purchase token is sent to
ARION analytics.

### Advertising

The free build uses Tapsell for a standard banner away from the counting surface and optional
rewarded videos. Tapsell may process device/advertising identifiers under its own privacy policy.
Rewarded videos are voluntary and only grant temporary decorative previews; they never unlock
Premium. Premium removes all advertising immediately.

### Security and retention

Local counting data remains on the device until you delete it or uninstall the app. ARION retains
analytics events and records according to the ARION service policy. The app does not sell personal
data. ARION owner credentials and OAuth client secrets are never embedded in the app.

### Children

The app is a general-audience religious counting tool and does not knowingly collect personal
information from children.

### Changes

This policy is updated with each release and should be hosted at a stable public URL before store
submission.

---

## فارسی

صلوات‌شمار آفلاین کار می‌کند و به حساب کاربری نیاز ندارد. شمارش‌ها، نشست‌ها، اهداف و تنظیمات
شما فقط روی دستگاهتان ذخیره می‌شوند. ورود با ARION اختیاری است و برنامه به‌صورت مهمان کاملاً
قابل استفاده است.

### اتصال ARION

برای ثبت باز شدن روزانهٔ برنامه و نحوهٔ استفاده از امکانات، این نسخه به ARION
(`https://arion.amiraligrr.ir`) متصل می‌شود. ARION این موارد را دریافت می‌کند:

- شناسهٔ ناشناس نصب و شناسه‌های برنامه/نشست؛
- نسخهٔ برنامه و SDK، پلتفرم، نسخهٔ سیستم‌عامل، مدل دستگاه و زبان؛
- رویدادهایی مثل باز شدن برنامه، شروع/پایان و مدت نشست، بازدید صفحه‌ها، تعداد شمارش‌ها،
  بازنشانی نشست، تنظیمات/پوسته/زبان انتخاب‌شده، اقدامات ذکر/هدف/تاریخچه، وضعیت خرید ویژه
  (بدون اطلاعات پرداخت یا توکن خرید) و رویدادهای اختیاری ورود/نمایهٔ ARION؛
- یک رکورد خلاصهٔ اعتبارسنجی‌شده از نشست‌های تمام‌شدهٔ شمارش (نام محلی ذکر، تعداد، هدف،
  تکمیل‌شدن، حالت شمارنده و مدت).

ARION به فایل‌های پشتیبان، فایل‌های خروجی، اطلاعات کارت بانکی، رمز عبور یا کد یک‌بارمصرف
شما دسترسی ندارد. این گزارش‌ها فقط برای تحلیل استفاده، پایداری و پشتیبانی برنامه به کار
می‌روند. شمارنده بدون ورود و بدون اینترنت کاملاً کار می‌کند؛ رویدادها ابتدا محلی ذخیره و پس
از برقراری اتصال ارسال می‌شوند.

### ورود با ARION (اختیاری)

اگر ورود را انتخاب کنید، SDK رسمی ARION یک مرورگر درون‌برنامه‌ای را برای OAuth 2.0
Authorization Code + PKCE S256 باز می‌کند. صلوات‌شمار هرگز شمارهٔ تلفن یا رمز عبور ARION شما
را نمی‌بیند و ذخیره نمی‌کند. پس از ورود، برنامه اطلاعات پایهٔ نمایه (مانند نام نمایشی، نام
کاربری و آواتار) را دریافت می‌کند و این نصب را به حساب ARION شما متصل می‌کند. توکن‌ها در
حافظهٔ خصوصی برنامه می‌مانند و هنگام خروج باطل می‌شوند. در کارت نمایه شمارهٔ تلفن یا اطلاعات
شخصی اضافه‌ای نمایش داده نمی‌شود.

### داده‌های ذخیره‌شده روی دستگاه

نشست‌ها، جمع‌های روزانه، اهداف، اذکار شخصی، تنظیمات و وضعیت نسخهٔ ویژه به‌صورت محلی روی
دستگاه ذخیره می‌شوند. کاربر می‌تواند از تنظیمات، داده‌های شمارش را حذف کند. پشتیبان JSON یا
خروجی CSV تنها وقتی ساخته می‌شود که کاربر خودش از انتخاب‌گر سند اندروید استفاده کند.
پشتیبان‌گیری خودکار ابری اندروید برای این برنامه غیرفعال است. فایل‌های پشتیبان دستی در اختیار
کاربر هستند و وضعیت نسخهٔ ویژه را شامل نمی‌شوند.

### پرداخت فروشگاهی

وقتی خرید درون‌برنامه‌ای فعال باشد، پرداخت‌ها از طرف مایکت یا کافه‌بازار پردازش می‌شوند.
برنامه فقط اطلاعات محصول و وضعیت خرید تأییدشده را برای فعال‌سازی نسخهٔ ویژه دریافت می‌کند.
اطلاعات کارت بانکی نزد فروشگاه می‌ماند و هرگز به برنامه نمی‌رسد. توکن خرید به تحلیل ARION
ارسال نمی‌شود.

### تبلیغات

نسخهٔ رایگان از تپسل برای یک بنر استاندارد دور از صفحهٔ شمارش و ویدیوهای جایزه‌ای اختیاری
استفاده می‌کند. تپسل ممکن است شناسه‌های دستگاه و تبلیغات را طبق سیاست خود پردازش کند.
ویدیوهای جایزه‌ای اختیاری‌اند و فقط پیش‌نمایش موقت پوسته می‌دهند؛ هرگز نسخهٔ ویژه را فعال
نمی‌کنند. نسخهٔ ویژه همهٔ تبلیغات را فوراً حذف می‌کند.

### امنیت و نگهداری

داده‌های محلی شمارش تا زمانی که کاربر آن‌ها را حذف کند یا برنامه را حذف کند روی دستگاه
می‌مانند. ARION رویدادهای تحلیلی و رکوردها را طبق سیاست سرویس ARION نگه می‌دارد. برنامه
داده‌های شخصی را نمی‌فروشد. اطلاعات ورود مالک ARION و کلیدهای محرمانهٔ OAuth هرگز در برنامه
قرار ندارند.

### کودکان

این برنامه یک ابزار عمومی ذکر است و آگاهانه اطلاعات شخصی از کودکان جمع‌آوری نمی‌کند.

### تغییرات

این سیاست با هر نسخه به‌روزرسانی می‌شود و پیش از ارسال به فروشگاه باید در یک نشانی عمومی
پایدار منتشر شود.
