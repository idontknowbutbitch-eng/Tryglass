# Glasmio على Android — تقرير التحليل الهندسي

> هذا التقرير يوثق فحص مستودع Glasmio الأصلي، وتجربة تصغير أصول SFCompose في مشروع Tryglass، ونتيجة APK التي تم تثبيتها بصرياً على هاتف Samsung M04. تاريخ إعداد الحزمة: 2027-01-01.

## 1. النتيجة التنفيذية

نجحنا في بناء تطبيق Android صغير يستخدم محرك Glasmio الحقيقي، مع الاحتفاظ بوحدة `glasmio-glass` وبكودها الأصلي، وتقليل بيانات SFCompose المضمّنة من الكتالوج الكامل إلى الأصول التي اكتشفها فاحص المصدر.

| القياس | البناء الكامل | البناء الانتقائي |
|---|---:|---:|
| APK bytes | 78,350,738 | 6,462,847 |
| MiB | 74.72 | 6.16 |
| SFCompose assets داخل APK | نحو 75.66 MB (75 ملف shard) | 11,954 bytes (3 ملفات) |
| classes.dex | 1,634,952 bytes | 1,634,952 bytes |
| native .so | 4 ABI variants | 4 ABI variants |

الانخفاض المحسوب من حجم APK بالبايت: **91.75%** (حوالي 12.12 مرة أصغر). أول APK اختُبر على الهاتف كان 6,462,727 bytes؛ إعادة البناء المضمّنة في هذه الحزمة بلغت 6,462,847 bytes، والفرق الصغير ناتج عن اختلافات بناء غير مؤثرة في القياس الأساسي. الاختبار الانتقائي لا يحذف محرك الزجاج ولا مكتبة JNI الأصلية. وقد ثبّت المستخدم التطبيق وأرسل لقطة شاشة تظهر الخلفية المموهة والمواد الزجاجية والشفافية/اللون بوضوح.

**مهم:** نتيجة النجاح تخص تطبيق الاختبار الذي لا يستعمل أيقونات SFCompose صراحةً. لا تعني أن حذف كتالوج الرموز مناسب لكل تطبيق. إذا أضيفت أيقونات لاحقاً، يجب أن تظهر أسماؤها في مصادر Kotlin/Java/XML التي يفحصها المولد أو تُضاف صراحةً إلى قائمة keep.

## 2. المستودع الأصلي ومصدر الحقيقة

- Upstream: https://github.com/NEORUAA/Glasmio
- الفرع: `main`
- Commit الذي ثُبّتت عليه هذه الحزمة: `ee1e02054de7e70339ee43f25a3efb5885c18350`
- Version المعلن في README: `0.1.8`
- Maven group: `io.github.neoruaa.glasmio`
- الرخصة الأساسية: Apache License 2.0
- المصدر الكامل غير المعدّل موجود داخل `upstream/Glasmio/` في هذه الحزمة. راجع LICENSE وTHIRD_PARTY_NOTICES داخل ذلك المجلد. لا تنسب المكتبة إلى تطبيق الاختبار.

هذه المكتبة مشروع Android مستقل بـ Kotlin وJetpack Compose. وهي لا تشغّل ملفات Apple Metal الثنائية؛ README ووثائق native-materials تصف إعادة تنفيذ Android مستقلة مبنية على تحليل/قياسات ووصفات مادية مستعادة.

## 3. خريطة الوحدات

| الوحدة | الدور |
|---|---|
| `glasmio-core` | Theme، ألوان، Typography، أشكال مستمرة، مسافات وحركة |
| `glasmio-glass` | Backdrop recording، blur، refraction، highlights، shadows، liquid morph |
| `glasmio-icons` | SFCompose renderer، أسماء الرموز، resolver وبيانات الرمز |
| `glasmio-ui` | أزرار، switches، sliders، قوائم، menus، alerts، sheets، toolbars |
| `glasmio-scaffold` | بنية الصفحات، insets، collapsing headers، overscroll وrefresh |
| `glasmio-preference` | واجهات تفضيلات جاهزة |
| `sample` | التطبيق التجريبي الشامل |

تبعيات `glasmio-glass` في ملف البناء تشمل Compose UI/Foundation/Material3، و`:glasmio-core`، و`:glasmio-icons`، و`io.github.kyant0:shapes:1.2.1`. كما تبني الوحدة مكتبة C++ عبر CMake/NDK.

## 4. كيف يعمل تأثير الزجاج؟

### 4.1 فصل الخلفية عن طبقة الواجهة

واجهة `GlasmioBackdropHost` هي نقطة الدخول الأساسية. تستقبل محتويين منفصلين:
- `sampledContent`: المحتوى الذي سيتم تسجيله/أخذ عينات منه.
- `overlayContent`: عناصر الواجهة والزجاج التي تُرسم فوق المصدر.

السبب مهم: إذا وضعت سطح الزجاج داخل المحتوى الذي يسجله كخلفية، سيبدأ السطح بأخذ عينة من نفسه (recursive/self-sampling). هذا يؤدي إلى feedback بصري أو نتائج غير صحيحة. لذلك يجب أن تكون الأسطح الزجاجية في overlay منفصل.

يقوم المضيف بإنشاء `LayerBackdrop`، ويربطه بـ `LocalGlassBackdrop` و`LocalControlLensHostBackdrop` و`LocalBlurBackdrop`. طبقة المصدر تسجل عبر modifier اسمه `layerBackdrop`، بينما طبقة الواجهة ترسم الزجاج فوقها.

### 4.2 تسجيل المصدر وتحويل الإحداثيات

نظام Backdrop ليس مجرد alpha أو لون نصف شفاف. واجهة `Backdrop` توفر عملية رسم المصدر داخل DrawScope مع معلومات Density وLayoutCoordinates وGraphicsLayer. توجد implementations مثل:
- `LayerBackdrop`
- `CanvasBackdrop`
- `CombinedBackdrop`
- `EmptyBackdrop`
- `CrossWindowBackdrop`

النسخة `CrossWindowBackdrop` تتعامل مع dialog/sheet التي تعمل في Compose window منفصل. لا يمكن الاعتماد على تحويل localPositionOf بين Compose owners مختلفين، لذلك يسجل المصدر إحداثيات الشاشة ثم يحولها إلى إحداثيات سطح الزجاج. توجد أيضاً حلول لمشاركة/تخزين rasterized backdrop وتجنب إعادة رسم المصدر أكثر من اللازم.

### 4.3 تركيب المادة

`GlassSurface` هو سطح Compose عالي المستوى. يأخذ shape وmaterial/emphasis والمحتوى، ويجمع عدة طبقات بصرية مستقلة، أهمها:
1. أخذ عينة من الخلفية المسجلة.
2. blur للمنطقة المأخوذة.
3. lens/refraction: إزاحة عينات اللون وفق المسافة الموقعة عن حدود الشكل واتجاه normal.
4. face/tint: معالجة لون المادة والسطوع والتشبع.
5. shape coverage وanti-aliasing.
6. edge/ring/highlight.
7. exterior وinner shadows.
8. رسم محتوى السطح في المقدمة مع clip مناسب.

ليس كل عنصر يمر بنفس recipe: أزرار التحكم مثل switch/slider/segmented tabs لها control-lens paths مختلفة عن GlassSurface العادي.

### 4.4 Blur وRefraction وShaders

توجد في `glass/render/effects` تأثيرات مثل `Blur` و`Lens` و`Vibrancy`. ويجمع `DrawBackdropModifier` هذه التأثيرات على backdrop أثناء الرسم.

يستخدم المشروع Android RuntimeShader/AGSL في المسارات المدعومة، مع fallback إلى blur القياسي أو material أبسط حسب إصدار Android. بحسب README: الحد الأدنى للمصدر Android 12 / API 31؛ بعض تأثيرات AGSL refraction تحتاج API 33، وAndroid 12/12L يستخدم blur قياسياً ومواد أبسط.

ملف `NativeGlassRefraction.kt` يحتوي scalar transfer functions لإزاحة refraction ووزنها. بصورة مفاهيمية، المسافة الموقعة عن الشكل تحدد مقدار الإزاحة، والـ gradient/normal يحدد اتجاهها. لا تختزل هذا إلى مجرد `Modifier.blur()`: blur مرحلة واحدة فقط من pipeline.

### 4.5 Geometry وSDF وNative code

المشروع يستخدم Signed Distance Fields/continuous shape geometry لحساب الحدود، normals، تغطية الحواف، وخصائص الانكسار والظلال. وحدة `glasmio-glass` تتضمن CMake target باسم `glasmio_liquid_menu_sdf` مبنياً من `liquid_menu_sdf.cpp`، وتستخدم SIMD implementations مثل ARM NEON على ARM64 وSSE2 على x86. هذا الكود مرتبط بحسابات contour/morph الخاصة بالقوائم السائلة؛ لا تفترض أن كل blur/refraction يتم عبر JNI. أجزاء كبيرة من renderer موجودة في Kotlin/Compose/AGSL.

### 4.6 Theme

`GlasmioTheme` يوفّر CompositionLocals للألوان، appearance، dimensions، shapes، spacing، typography والنصوص. استخدم Theme حول الشاشة قبل استخدام الأسطح. يمكن تخصيص الألوان والخطوط دون استبدال renderer.

## 5. لماذا كان APK ضخماً؟

المشكلة لم تكن أساساً DEX أو كود Compose.

في البناء الكامل، فحص APK كشف:
- 75 ملفاً ضمن `assets/glasmio/sfcompose/` بأحجام تقارب 1 MiB لكل shard.
- مجموع الحجم غير المضغوط لهذه الأصول: 75,658,190 bytes.
- DEX: 1,634,952 bytes فقط.
- ملفات native كانت بضعة MiB مجتمعة عبر عدة ABI.

هذه الأصول ناتجة عن نظام SFCompose، وهو نظام رسم رموز متجهة يعتمد على بيانات catalog/payloads. الملفات `.sfc` ليست 75 أيقونة منفردة؛ هي shards تحمل payloads متعددة مع index يربط logical asset path بموقعه داخل shard.

## 6. كيف يعمل تقليل الحجم بالضبط؟

### 6.1 آلية المكتبة الأصلية

ملف `glasmio-icons/build.gradle.kts` يسجل Gradle task اسمها `PackageSfComposeAssets`. المهمة تستدعي:
`python3 scripts/package_sfcompose.py`

المهمة تتلقى:
- SFCompose build-data catalog ZIP.
- Font/symbol catalog Kotlin file.
- Source roots التي سيتم فحصها.
- قائمة رموز إضافية `--keep`.
- مجلد output للأصول المولدة.

في البناء الافتراضي، `componentSources` هي كل subprojects التي تبدأ أسماؤها بـ `glasmio-`. لذلك يفحص المولد مصادر جميع وحدات Glasmio، ثم يضيف أي host source roots.

### 6.2 فحص المصادر

في `scripts/package_sfcompose.py`:
- يقرأ ملفات `.kt`, `.java`, `.xml`.
- يستخرج النصوص التي تطابق regex `"([a-z0-9.]+)"`.
- يضيف أسماء XML النصية المناسبة.
- يجمع الأسماء المستخدمة.
- يطابق aliases مع الأسماء canonical.
- يبني closure للملفات اللازمة لكل رمز مختار من catalog.

هذه عملية static source scan، وليست تحليل runtime كامل. لذلك أسماء الرموز التي تأتي من API أو remote config أو database أو concatenation أو متغيرات غير ظاهرة كنصوص literal قد لا يتم اكتشافها. أضفها إلى `glasmio.sfcompose.keep` أو مررها عبر `--keep` عندما تكون مطلوبة ديناميكياً.

### 6.3 ضغط وتجزئة الأصول

الـ packager:
- يقرأ `index.json.gz` و`payloads.bin` من catalog.
- يتحقق من SHA-256 لكل payload.
- يزيل بعض animation-specific fields للمدخلات static.
- يعيد ضغط الوثائق باستخدام gzip.
- يجمع الملفات الصغيرة في shards لا تتجاوز 1 MiB.
- يكتب `index.sfc` بصيغة تبدأ بـ `GSFC1` وتحتوي مسار كل payload ورقم shard والoffset والطول.
- يكتب `names.sfc` لربط aliases بالأسماء canonical.

وقت التشغيل، `GlasmioSfComposeAssets.kt` يقرأ index، يحدد shard/offset/length، ويقرأ payload المطلوب. كما ينشئ `SymbolAssetStore` ويشارك cache الرموز. `SfComposeIcon.kt` يحل الاسم ويحمّل glyph على dispatcher مناسب ويحتفظ بذاكرة مؤقتة صغيرة للرموز الأخيرة.

### 6.4 التعديل الذي نفذناه

في فرع Tryglass `selective-sf-symbol-assets`:
- استخدمنا Glasmio كمصدر Gradle composite build بدلاً من الاعتماد على artifact binary فقط.
- عدّل workflow مؤقتاً ملف `Glasmio/glasmio-icons/build.gradle.kts` أثناء CI.
- بدّلنا قائمة source scan الافتراضية التي تشمل كل `glasmio-*` إلى:
  - `:glasmio-core/src/main`
  - `:glasmio-glass/src/main`
- وأضفنا source root الخاص بالتطبيق:
  - `app/src/main`
- لم نزلنا وحدة `glasmio-icons` من dependency graph؛ `glasmio-glass` ما زال يعلنها كـ API dependency.
- الذي تم تقليصه هو **بيانات الرموز المعبأة**، وليس محرك الزجاج أو كل كود وحدة الأيقونات.

لماذا هذا آمن لتطبيق الاختبار؟ لأنه لا يستعمل SFCompose symbols في واجهته؛ النصوص والأشكال المرسومة في التطبيق لا تحتاج catalog كامل. يجب إعادة تقييم هذا الاختيار عند إدخال الأيقونات.

### 6.5 النتيجة التي قسناها

APK الانتقائي:
- الحجم: 6,462,847 bytes.
- مجلد SFCompose: 3 ملفات فقط (0.sfc + index.sfc + names.sfc) بمجموع 11,954 bytes.
- DEX بقي 1,634,952 bytes.
- المكتبات native بقيت مضمّنة لجميع ABI الأربعة: arm64-v8a, armeabi-v7a, x86, x86_64.
- مكتبة ARM64 `libglasmio_liquid_menu_sdf.so` بقيت موجودة (1,206,248 bytes).

هذه مقارنة دقيقة مع APK الكامل السابق البالغ 78,350,738 bytes. الاختلاف الأكبر جاء من أصول SFCompose، لا من R8. R8 كان مفعّلاً في Release، لكن DEX لم يتغير في المقارنة المسجلة.

## 7. إعادة البناء

### الأدوات والإصدارات
- JDK 21
- Gradle 9.6.0
- Android SDK Platform 37.1
- Build Tools 36.0.0
- NDK 27.1.12297006 وCMake 3.22.1 لمكتبة Glasmio الأصلية
- Android minSdk 31

### البناء من مشروع الاختبار
المشروع في `test-app/` ضمن هذه الحزمة. يستخدم `includeBuild("Glasmio")` مع dependency substitution لوحدات glass/core/icons. في GitHub Actions يتم checkout للمكتبة الأصلية بجانب التطبيق، ثم تطبيق patch محلي أثناء CI لتحديد source roots، ثم:

```bash
gradle --no-daemon :app:assembleRelease \
  -Pglasmio.sfcompose.sourceRoots="$GITHUB_WORKSPACE/app/src/main"
```

ملاحظة: patch CI يغير قائمة `componentSources` إلى core + glass فقط، بينما خاصية Gradle تضيف app source root. إذا تغير كود المولد أو صيغة build.gradle.kts في upstream، يجب تحديث patch والتحقق من log. لا تطبق هذا التعديل بشكل أعمى على مشروع آخر.

## 8. دمج Glasmio في تطبيق Android لاحقاً

لإضافة تأثير الزجاج فقط:
1. ابدأ بـ Compose app وJDK 21 وminSdk 31.
2. أضف Google Maven وMaven Central.
3. أضف `io.github.neoruaa.glasmio:glasmio-glass:0.1.8`؛ هذه الوحدة تعرض core/icons transitive حسب Gradle metadata.
4. لف الشاشة بـ `GlasmioTheme`.
5. لف محتوى الصفحة بـ `GlasmioBackdropHost`.
6. ضع الخلفية الحقيقية في `sampledContent` والأسطح في `overlayContent`.
7. لا تضع glass surfaces داخل sampled layer.
8. استخدم `GlassSurface` ومواد مثل `NavigationGlassMaterial.RegularMedium`, `RegularSmall`, `Clear`.
9. أعد تشغيل build مع اختيار SFCompose assets مناسب بعد إضافة الرموز.

نموذج استخدام أساسي:

```kotlin
GlasmioTheme(isDark = true) {
    GlasmioBackdropHost(
        modifier = Modifier.fillMaxSize(),
        sampledContent = {
            Box(Modifier.fillMaxSize().background(myBackground))
        },
        overlayContent = {
            GlassSurface(
                modifier = Modifier.fillMaxWidth().height(88.dp),
                material = NavigationGlassMaterial.RegularMedium,
            ) {
                Text("Liquid Glass")
            }
        },
    )
}
```

هذا pseudo-example مختصر؛ راجع test-app/MainActivity.kt وملفات upstream docs للأسماء والتواقيع الدقيقة.

## 9. قيود واحتياطات مهمة

- Glasmio مكتبة Android/Jetpack Compose؛ ليست SwiftUI ولا يمكن نقلها مباشرة إلى iOS. المقصود هنا بناء واجهات بأسلوب iOS Liquid Glass على Android.
- لا تدّع أنها Apple framework رسمية. هي إعادة تنفيذ مستقلة من طرف ثالث.
- لا تدّع bit-exact GPU equivalence مع iOS؛ وثائق upstream تذكر اختلافات precision/formats وAndroid rendering.
- Android 12/12L يستخدم مسارات أبسط؛ بعض refraction shaders تحتاج API 33.
- لا تحذف `glasmio-icons` من dependencies عشوائياً: `glasmio-glass` يعلنها dependency.
- لا تحذف كل `.sfc` إذا التطبيق يستعمل الرموز؛ احتفظ بكل الرموز المستخدمة runtime.
- لا تخلط حجم ZIP artifact بحجم APK. قياس 6,462,847 bytes هو ملف APK نفسه.
- نسخة Release الاختبارية موقعة بمفتاح debug في workflow، وليست إصدار متجر إنتاجياً.
- احتفظ برخصة Apache-2.0 وإشعارات التبعيات الخارجية عند إعادة التوزيع.
- لا تعتبر نجاح التثبيت على جهاز واحد ضماناً لكل الأجهزة أو إصدارات Android.

## 10. ملفات المصدر المهمة للقراءة

- `upstream/Glasmio/README.md`
- `upstream/Glasmio/docs/backdrop.md`
- `upstream/Glasmio/docs/native-materials.md`
- `upstream/Glasmio/glasmio-glass/src/main/java/io/github/neoruaa/glasmio/glass/GlassBackdrop.kt`
- `upstream/Glasmio/glasmio-glass/src/main/java/io/github/neoruaa/glasmio/glass/GlassSurface.kt`
- `upstream/Glasmio/glasmio-glass/src/main/java/io/github/neoruaa/glasmio/glass/render/`
- `upstream/Glasmio/glasmio-glass/src/main/java/io/github/neoruaa/glasmio/glass/render/optics/NativeGlassRefraction.kt`
- `upstream/Glasmio/glasmio-glass/src/main/cpp/liquid_menu_sdf.cpp`
- `upstream/Glasmio/glasmio-icons/build.gradle.kts`
- `upstream/Glasmio/scripts/package_sfcompose.py`
- `upstream/Glasmio/glasmio-icons/src/main/java/io/github/neoruaa/glasmio/icons/GlasmioSfComposeAssets.kt`

## 11. تعليمات لنموذج AI أو مبرمج يستلم هذه الحزمة

أنت تعمل على تطبيق Android يستخدم Glasmio 0.1.8. اقرأ هذا التقرير ثم اقرأ المصدر الكامل الموجود في `upstream/Glasmio/` قبل اقتراح تعديل. لا تخترع API. حافظ على فصل sampledContent عن overlayContent. لا تحذف وحدة icons من dependency graph؛ إذا أردت تصغير APK فعدّل فقط عملية انتقاء SFCompose assets، واحتفظ بكل الرموز التي يمكن استدعاؤها runtime. بعد كل تعديل:
- ابنِ Release APK.
- قِس الحجم بالبايت.
- افحص `assets/glasmio/sfcompose/` وملفات `lib/<abi>/`.
- تحقق أن محرك الزجاج وملفاته native ما زالت موجودة.
- اختبر على جهاز فعلي.
- أبلغ عن الفروقات الفعلية ولا تخلط بين APK وartifact ZIP.

الهدف النهائي: بناء Android UI قوي بأسلوب iOS Liquid Glass باستخدام renderer Glasmio الحقيقي، مع الحفاظ على الأداء، قابلية الصيانة، حقوق المصدر، ومرونة إضافة الرموز لاحقاً.
