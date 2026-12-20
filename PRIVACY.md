# Privacy Policy — UI Keyboard / سياسة الخصوصية

Last updated / آخر تحديث: 2026-12-20

[English](#english) · [العربية](#arabic)

---

<a name="english"></a>
## English

**UI Keyboard** is a free, open-source keyboard for Android (a fork of FlorisBoard, Apache License 2.0), developed by Khaled Yagami.

**In short: the app does not collect, send or share any data. Everything stays on your phone.**

### No internet access
The app does not request the Android INTERNET permission, so it cannot send anything over the network. It has no accounts, no analytics, no advertising and no crash-report upload.

### What the app stores on your phone
- **Settings and themes**: your preferences, custom themes and the pictures you pick for them.
- **Word suggestions (learning)**: the words you type are learned on the phone to improve suggestions. Learning is off in password fields and in incognito mode. You can clear it any time from Settings > Typing > "Clear what the keyboard learned".
- **Clipboard history**: kept on the phone only, and can be cleared.
- **Wallet (cards and logins)**: stored encrypted (AES-GCM, with a key held in the Android Keystore) and opened only after you confirm with your fingerprint or screen lock. The card security code (CVV) is never stored. Pictures you attach to wallet entries are stored on the phone and are not encrypted.
- **Backups you create**: a backup file is created only when you ask for it, and is saved where you choose. You can protect it with a password; without a password it is not encrypted and may contain sensitive information, so keep it safe.

### Permissions
- **Microphone (RECORD_AUDIO)**: used only for the built-in voice typing, only while you use it. Speech recognition is performed by the speech-recognition service of your Android device (usually provided by Google), not by this app. Depending on your device and its settings, that service may process audio online under its own provider's privacy policy. UI Keyboard itself does not record, keep or send audio.
- **Vibration (VIBRATE)**: key press feedback.
- **Notifications (POST_NOTIFICATIONS)**: local notifications from the app only.
- **Biometrics / screen lock**: used only to unlock the wallet; the fingerprint data never reaches the app.

### Text you type
A keyboard can technically see what you type. UI Keyboard uses it only on the phone for suggestions, learning and the optional features you turn on (for example, offering to save a login or filling card fields). Nothing you type is sent anywhere.

### Android backup
Android's automatic backup may copy the app's settings to your own Google account if you have that feature turned on in your phone. The wallet is not part of it.

### Third parties
The app contains no third-party tracking code. The word lists come from the FrequencyWords project (CC BY-SA 4.0) and are bundled in the app when it is built.

### Children
The app is not directed to children and collects no personal data from anyone.

### Changes and contact
If this policy changes, the new version will be published at this address with a new date.
Questions: open an issue at https://github.com/kirito-1001/UI-keyboard/issues · Source code: https://github.com/kirito-1001/UI-keyboard

---

<a name="arabic"></a>
<div dir="rtl">

## العربية

**UI Keyboard** كيبورد مجاني ومفتوح المصدر لأندرويد (نسخة معدّلة من FlorisBoard بترخيص Apache 2.0)، من تطوير خالد يغمي.

**باختصار: التطبيق لا يجمع أي بيانات ولا يرسلها ولا يشاركها. كل شيء يبقى على هاتفك.**

### لا يوجد اتصال بالإنترنت
التطبيق لا يطلب إذن الإنترنت (INTERNET)، فلا يستطيع إرسال أي شيء عبر الشبكة. لا توجد حسابات ولا تحليلات ولا إعلانات ولا رفع لتقارير الأعطال.

### ما الذي يحفظه التطبيق على هاتفك
- **الإعدادات والثيمات**: تفضيلاتك وثيماتك المخصصة والصور التي تختارها لها.
- **اقتراحات الكلمات (التعلّم)**: الكلمات التي تكتبها يتعلمها التطبيق على الهاتف لتحسين الاقتراحات. التعلّم متوقف في حقول كلمات المرور وفي وضع التخفي، ويمكنك مسحه في أي وقت من الإعدادات > الكتابة > «مسح ما تعلّمه الكيبورد».
- **سجل الحافظة**: يبقى على الهاتف فقط ويمكن مسحه.
- **المحفظة (البطاقات وبيانات الدخول)**: تُحفظ مشفّرة (AES-GCM بمفتاح داخل Android Keystore) ولا تُفتح إلا بعد تأكيدك ببصمتك أو قفل الشاشة. رمز أمان البطاقة (CVV) لا يُحفظ أبدًا. الصور التي تضيفها لعناصر المحفظة تُحفظ على الهاتف وهي غير مشفّرة.
- **النسخ الاحتياطية التي تنشئها**: لا يُنشأ ملف نسخة احتياطية إلا عندما تطلبه، ويُحفظ في المكان الذي تختاره. يمكنك حمايته بكلمة مرور؛ وبدونها لا يكون مشفّرًا وقد يحتوي على معلومات حساسة، فاحفظه بعناية.

### الأذونات
- **الميكروفون (RECORD_AUDIO)**: يُستخدم فقط للإدخال الصوتي المدمج وفقط أثناء استخدامك له. التعرف على الكلام تقوم به خدمة التعرف على الكلام في جهازك (غالبًا من Google) وليس هذا التطبيق. وحسب جهازك وإعداداته قد تعالج تلك الخدمة الصوت عبر الإنترنت وفق سياسة خصوصية مزوّدها. أما UI Keyboard فلا يسجّل الصوت ولا يحتفظ به ولا يرسله.
- **الاهتزاز (VIBRATE)**: لإحساس الضغط على المفاتيح.
- **الإشعارات (POST_NOTIFICATIONS)**: إشعارات محلية من التطبيق فقط.
- **البصمة / قفل الشاشة**: تُستخدم لفتح المحفظة فقط، وبيانات البصمة لا تصل إلى التطبيق.

### ما تكتبه
الكيبورد يستطيع تقنيًا رؤية ما تكتب. UI Keyboard يستخدمه على الهاتف فقط للاقتراحات والتعلّم والميزات الاختيارية التي تشغّلها (مثل اقتراح حفظ حساب أو ملء حقول البطاقة). لا يُرسل شيء مما تكتبه إلى أي جهة.

### النسخ الاحتياطي في أندرويد
قد ينسخ النسخ الاحتياطي التلقائي في أندرويد إعدادات التطبيق إلى حسابك في Google إذا كانت هذه الميزة مفعّلة في هاتفك. المحفظة ليست جزءًا منه.

### أطراف ثالثة
لا يحتوي التطبيق على أي كود تتبّع من أطراف ثالثة. قوائم الكلمات من مشروع FrequencyWords (CC BY-SA 4.0) وتُضمَّن في التطبيق عند بنائه.

### الأطفال
التطبيق غير موجّه للأطفال ولا يجمع بيانات شخصية من أي أحد.

### التغييرات والتواصل
إذا تغيّرت هذه السياسة فستُنشر النسخة الجديدة في هذا العنوان بتاريخ جديد.
للاستفسار: افتح موضوعًا (Issue) في https://github.com/kirito-1001/UI-keyboard/issues · الكود المصدري: https://github.com/kirito-1001/UI-keyboard

</div>
