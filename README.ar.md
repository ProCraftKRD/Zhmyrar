<div align="center" dir="rtl">

[**English**](README.md) &nbsp;·&nbsp; [**کوردی (سۆرانی)**](README.ckb.md) &nbsp;·&nbsp; **العربية**

<br />

<img src="assets/hero.svg" alt="محاسب v2.0.0 — تطبيق أندرويد أصلي للوزن والتسعير والإيصالات" width="100%" />

<br /><br />

<a href="https://github.com/ProCraftKRD/Zhmyrar/releases/latest"><img src="https://img.shields.io/badge/Download-v2.0.0-3482FF?style=for-the-badge" alt="Download v2.0.0" /></a>
&nbsp;
<a href="#البدء-والبناء"><img src="https://img.shields.io/badge/Android-8.0%2B-0F766E?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" /></a>
&nbsp;
<a href="#المزايا-الرئيسية"><img src="https://img.shields.io/badge/Languages-EN%20%7C%20CKB%20%7C%20AR-1A417A?style=for-the-badge" alt="EN | CKB | AR" /></a>
&nbsp;
<a href="#التحقق-من-الإصدار"><img src="https://img.shields.io/badge/Tests-25%2F25-15803D?style=for-the-badge" alt="Tests 25/25" /></a>

</div>

---

> [!NOTE]
> **محاسب (Zhmyrar · ژمێرەر)** تطبيق أندرويد أصلي سريع يعمل بدون إنترنت لحساب أوزان وأسعار المواد وإدارة إيصالات المستودعات، من تطوير **محمد صابر ([ProCraftKRD](https://github.com/ProCraftKRD))**. تم التخلي بالكامل عن **Capacitor/WebView** في الإصدار `2.0.0` وإعادة بناء التطبيق بـ **Kotlin و Jetpack Compose** وتصميم **MIUIX (HyperOS)**.

---

## المزايا الرئيسية

- **حاسبة فورية ولوحة أرقام مخصصة:** 33 مادة افتراضية (معادن ومواد غذائية) مع دعم المواد المخصصة وحساب فوري للمجموع والأرقام العربية والإنجليزية.
- **دمج ذكي ومزامنة تلقائية للأسعار:** دمج العناصر المتشابهة تلقائياً مع سجل الإضافات، وتحديث أسعار العناصر المطابقة في السلة عند تعديل السعر الأساسي.
- **واجهة HyperOS / MIUIX + 10 لوحات ألوان:** خلفية نقية (`#F7F7F7` فاتح / `#000000` داكن OLED)، شعار ديناميكي يتطابق مع الثيم النشط، و10 لوحات ألوان.
- **حجم العرض وسهولة القراءة:** 4 أوضاع (**مضغوط / عادي / كبير / كبير جداً**) تتكيف مع جميع أحجام الشاشات وDPI وحجم خط النظام.
- **دعم ثلاثي اللغات كامل (RTL/LTR):** تبديل فوري بين **العربية (محاسب)** و**الكردية السورانية (ژمێرەر)** و**الإنجليزية (Zhmyrar)** مع أسماء أيقونات مترجمة.
- **انتقالات سلسة و Predictive Back:** انتقالات أفقية اتجاهية بين التبويبات، إظهار شاشة الحاسبة مباشرة خلف الشاشة أثناء السحب للخلف، تدرج إضاءة شريط التنقل السفلي بنسبة 1:1 مع حركة الإصبع، وإغلاق ناعم للبطاقات العائمة نحو الأسفل.
- **طباعة حرارية ذكية (58mm / 80mm):** تصفية أجهزة البلوتوث لإظهار الطابعات الحرارية فقط (وإخفاء السماعات والسيارات والهواتف والساعات)، مع مفتاح **تفعيل/إيقاف نظام الطباعة**.
- **مصمم إيصالات مباشر وتكامل تيليجرام:** معاينة فورية للإيصال، إرسال تلقائي أو يدوي لتيليجرام، وأرشيف محلي قابل للبحث.
- **إدارة الفئات وإعادة الترتيب السلس:** قائمة فئات متوافقة مع الثيم مع خيار **إضافة تصنيف جديد**، وسحب وإفلات سلس داخل كل فئة مع ترتيب ثابت للفئات.

---

## الحجم والأداء

| الإصدار | البنية | تقليص الحجم | حجم APK |
| :--- | :--- | :---: | :---: |
| **`v1.3.3` (سابقاً)** | Capacitor + WebView | معطّل | `15.42 MB` |
| **`v2.0.0` (الحالي)** | Kotlin + Compose + MIUIX | R8 Full Mode + Resource Shrinking | **`1.62 MB` (`89.5%` أصغر)** |

---

## التحقق من الإصدار

| البند | القيمة |
| :--- | :--- |
| **Package / Application ID** | `com.procraftkrd.zhmyrar` / `com.zhmyrar.procraftkrd` |
| **الإصدار** | `2.0.0` (`versionCode 9`) |
| **الاختبارات (Unit Tests)** | **`25 / 25`** ضمن 7 مجموعات |
| **حجم Release APK** | **`1.62 MB`** (`1,700,904` بايت) |
| **SHA-256** | `B37DE6F79CC3312EDBC660F2164895BA078985DCCA76A75AE625641B35A72DC4` |

---

## البدء والبناء

```bash
git clone https://github.com/ProCraftKRD/Zhmyrar.git
cd Zhmyrar
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew assembleRelease
```

---

<div align="center" dir="rtl">

تطوير **محمد صابر ([ProCraftKRD](https://github.com/ProCraftKRD))**

[ملاحظات الإصدار](docs/releases/v2.0.0.md) &nbsp;·&nbsp;
[سجل التغييرات](CHANGELOG.md) &nbsp;·&nbsp;
[تيليجرام](https://t.me/ProCraftKRD)

</div>
