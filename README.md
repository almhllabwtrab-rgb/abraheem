# ميزان العدالة — تطبيق إدارة مكاتب المحاماة والقضايا (Android - Kotlin & Jetpack Compose)

## المعمارية والتقنيات المستخدمة
- **اللغة وواجهة المستخدم:** Kotlin + Jetpack Compose + Material 3 مع دعم كامل لاتجاه RTL.
- **المعمارية:** MVVM + Repository Pattern + Kotlin Coroutines & StateFlow.
- **قاعدة البيانات (Offline-First):** Room Database بالجداول التالية: `cases`, `sessions`, `payments`, `documents`.
- **نظام التنبيهات الذكي:** `AlarmManager` (`setAlarmClock`) + `WorkManager` (`AlarmBackupWorker`) + `BootReceiver` لإطلاق شاشة منبه كاملة (`AlarmActivity` مع `FullScreenIntent`) قبل موعد الجلسة بيوم في الساعة المحددة بالإعدادات.
- **الإعدادات والانتقالات:**
  - شاشة إعدادات متكاملة (`SettingsScreen`) للتحكم في اسم المكتب، العملة، وقت التنبيه اليومي، الوضع الليلي (Dark Mode)، قفل البصمة (`BiometricPrompt`)، والنسخ الاحتياطي المشفر (`AES-256`).
  - انتقالات سلسة ومخصصة (`slideInHorizontally` / `slideOutHorizontally` / `fadeIn` / `AnimatedContent`) متوافقة مع اتجاه القراءة العربي RTL.

## خطوات التشغيل في Android Studio
1. فك الضغط عن الملف المضغوط `LawFirmManagerApp.zip`.
2. افتح مجلد `LawFirmManagerApp` عبر **File > Open** في Android Studio (إصدار Hedgehog أو أحدث).
3. انتظر اكتمال مزامنة Gradle، ثم شغّل التطبيق على محاكي أو هاتف أندرويد (Android 8.0 / API 26 فأعلى).
