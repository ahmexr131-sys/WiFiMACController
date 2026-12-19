WiFi MAC Controller - مشروع Android مستقل

هذا أرشيف مشروع Android Studio (مصدر التطبيق)، وليس APK مثبتاً جاهزاً.
بيئة البناء الحالية لا تحتوي Android SDK أو Gradle، لذلك لم أتمكن من إخراج APK موقّع هنا.

البناء:
1) افتح Android Studio.
2) اختر Open ثم اختر مجلد WiFiMACController بعد فك الضغط.
3) انتظر Gradle Sync مع تثبيت Android SDK Platform 35.
4) Build > Build APK(s).
5) ستجد APK في app/build/outputs/apk/debug/app-debug.apk.

الاستخدام:
- ثبّت التطبيق.
- افتحه واضغط تحديث العنوان.
- أدخل MAC صالحاً أو اضغط توليد عنوان عشوائي.
- اضغط تغيير MAC الآن وامنح Magisk صلاحية Root.

ملاحظات:
- التطبيق يستهدف wlan0 كما تم تحديده في الجهاز.
- يطلب تغيير MAC عبر ip link؛ لا يغيّر إعدادات EFS/NVRAM/المعايرة.
- قد يعيد MIUI/Qualcomm العنوان أثناء تهيئة Wi-Fi أو الاتصال.
- التحقق داخل التطبيق يعرض ما تعلنه واجهة النواة مباشرة بعد الأمر؛ لا يضمن ما يراه الراوتر.
