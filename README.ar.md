<div align="center" dir="rtl">

[**English**](README.md) &nbsp;·&nbsp; [**کوردی (سۆرانی)**](README.ckb.md) &nbsp;·&nbsp; **العربية**

<br />

<img src="assets/hero.png" alt="محاسب v2.0.0 — تطبيق أندرويد أصلي للوزن والتسعير والإيصالات" width="100%" />

<br /><br />

<a href="https://github.com/ProCraftKRD/Zhmyrar/releases/latest"><img src="https://img.shields.io/github/v/release/ProCraftKRD/Zhmyrar?label=Download%20v2.0.0&style=for-the-badge&color=3482FF" alt="Download v2.0.0" /></a>
&nbsp;
<a href="#البدء-والبناء"><img src="https://img.shields.io/badge/Android-8.0%2B-0F766E?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" /></a>
&nbsp;
<a href="#المزايا-الرئيسية"><img src="https://img.shields.io/badge/Languages-EN%20%7C%20CKB%20%7C%20AR-1A417A?style=for-the-badge" alt="EN | CKB | AR" /></a>
&nbsp;
<a href="#المزايا-الرئيسية"><img src="https://img.shields.io/badge/Offline--First-Zero%20Ads-111827?style=for-the-badge" alt="Offline-First Zero Ads" /></a>

</div>

---

> [!NOTE]
> **محاسب (Zhmyrar · ژمێرەر)** تطبيق أندرويد أصلي سريع يعمل بدون إنترنت لحساب أوزان وأسعار المواد وإدارة إيصالات المستودعات، من تطوير **محمد صابر ([ProCraftKRD](https://github.com/ProCraftKRD))**. مبني بـ **Kotlin و Jetpack Compose** وتصميم **MIUIX (HyperOS)** بحجم **`1.64 MB`** فقط.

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
