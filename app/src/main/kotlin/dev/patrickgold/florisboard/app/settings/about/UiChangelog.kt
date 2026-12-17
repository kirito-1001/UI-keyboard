/*
 * Copyright (C) 2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.florisboard.app.settings.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.R
import org.florisboard.lib.compose.stringRes

/**
 * One card of the in-app changelog. [version] is the commit (the sha shown at the end of the version string in
 * Settings > About) in which these changes were made.
 *
 * NEW ENTRIES GO AT THE TOP OF [UiChangelogEntries] (newest first).
 */
data class UiChangelogEntry(
    val version: String,
    val ar: List<String>,
    val en: List<String>,
)

val UiChangelogEntries = listOf(
    UiChangelogEntry(
        version = "bbc70ea",
        ar = listOf(
            "تم تحسين ميزة لمعة المفاتيح وأصبح اسمها \"انعكاسات الضوء\": ظل ناعم ينزل من الحافتين العلوية واليسرى، وتوهج، وحافة لامعة أنعم. وأضفنا اختيار اللون: تلقائي أو أزرق سماوي أو أسود أو أبيض. الشدة الافتراضية 30٪ والميزة مطفأة افتراضيًا.",
        ),
        en = listOf(
            "The key shine was improved and is now called \"Light reflections\": a soft shadow falling from the top and left edges, a glow and a softer glossy rim. A color choice was added: automatic, sky blue, black or white. The default strength is 30% and it is off by default.",
        ),
    ),
    UiChangelogEntry(
        version = "d3ff341",
        ar = listOf(
            "ميزة جديدة في المظهر: لمعة المفاتيح. حافة لامعة وتوهج في الزاوية العليا اليسرى لكل مفتاح، أسود على المفاتيح الفاتحة وأبيض على الداكنة، مع شريط للتحكم بالشدة. مطفأة افتراضيًا.",
        ),
        en = listOf(
            "New in Appearance: Key shine. A glossy rim and a glow in the upper left corner of every key, black on light keys and white on dark keys, with a strength slider. Off by default.",
        ),
    ),
    UiChangelogEntry(
        version = "64bc7c0",
        ar = listOf(
            "بطاقات اختيار الثيم الجاهز (النهاري والليلي) بتصميم جديد: أزرار اللوحة بأيقونات، وتحتها رمز الشمس أو القمر.",
            "في صفحة الثيمات المخصصة زر \"إضافة\" يفتح قائمة: إنشاء جديد، أو إضافة ثيم من ذاكرة الهاتف.",
        ),
        en = listOf(
            "The ready-theme picker cards (day and night) have a new design: keyboard keys with icons, and a sun or moon below.",
            "The custom themes page has an \"Add\" button with a menu: create a new theme, or add a theme file from storage.",
        ),
    ),
    UiChangelogEntry(
        version = "1b8e7f7",
        ar = listOf(
            "تمت إضافة محرك ثيمات كامل، ويمكنك الآن تخصيص المظهر لكل من: خلفية لوحة المفاتيح، وأزرار الحروف والأرقام، وأزرار الوظائف، وأزرار تعديل النص، وأزرار لوحة الشعار.",
            "يمكنك إرسال الثيمات المخصصة واستقبالها ومشاركتها.",
            "تمت مراجعة التأثيرات البصرية للبطاقات في هذه النسخة عن طريق أم كرما وحموزة، ربنا يديها الصحة ويسترها على حتة العقل اللي باقية لها.",
        ),
        en = listOf(
            "A complete theme engine was added: you can now customize the keyboard background, the letter and digit keys, the function keys, the edit-text keys and the keys of the logo grid.",
            "You can send, receive and share custom themes.",
        ),
    ),
    UiChangelogEntry(
        version = "746199c",
        ar = listOf(
            "الثيمات المخصصة: يمكنك الآن إعطاء كل ثيم اسمًا (اختياريًا) يظهر تحت بطاقته.",
            "زر مشاركة على بطاقة الثيم المخصص: يرسل نسخة من الثيم عبر ميزة المشاركة، وعند وصولها إلى هاتف آخر يفتحها المستخدم بواسطة لوحة المفاتيح فيُضاف الثيم إلى ثيماته المخصصة ويُطبَّق.",
        ),
        en = listOf(
            "Custom themes: you can now give each theme an optional name, shown under its card.",
            "A share button on custom theme cards sends a copy of the theme through the share sheet; opened with the keyboard on another phone, it is added to that phone's custom themes and applied.",
        ),
    ),
    UiChangelogEntry(
        version = "e01c08f",
        ar = listOf(
            "في صفحة الثيمات المخصصة تظهر لوحة المفاتيح للمعاينة تحت البطاقات عند اختيار ثيم.",
        ),
        en = listOf(
            "The custom themes page now shows the keyboard under the cards so you can preview a theme when you pick it.",
        ),
    ),
    UiChangelogEntry(
        version = "ef965c1",
        ar = listOf(
            "اختيار النمط الليلي والنهاري صار بطاقات: كل بطاقة معاينة لأزرار اللوحة بألوان الثيم نفسه، والكتابة داخلها تتبع لغة التطبيق.",
        ),
        en = listOf(
            "The day and night theme pickers are now cards: each card previews keys in the theme's own colors, and the text inside follows the app language.",
        ),
    ),
    UiChangelogEntry(
        version = "6b8a746",
        ar = listOf(
            "الثيمات المخصصة: يمكنك الآن اختيار صورة لأزرار لوحة تعديل النص (تظهر في الزر المفعّل فقط) ولأزرار لوحة الشعار ولزر التنبؤ بالكلمات (تظهر عند إيقافه).",
            "في صفحة الثيم المخصص يظهر لكل مكان شكل الزر نفسه مع الصورة المختارة بدل أيقونة الإضافة.",
        ),
        en = listOf(
            "Custom themes: you can now pick a picture for the edit text panel buttons (shown only on enabled buttons), the logo panel buttons and the word suggestions key (shown while it is off).",
            "In the custom theme page every place shows the key itself with the chosen picture instead of the add icon.",
        ),
    ),
    UiChangelogEntry(
        version = "345f03b",
        ar = listOf(
            "محرر الصور: بعد اختيار صورة للثيمات المخصصة أو كخلفية يمكنك تحريكها وتكبيرها لقص الجزء الذي تريده، وتدويرها وقلبها، وتغيير السطوع والتباين والتشبّع.",
        ),
        en = listOf(
            "Picture editor: after choosing a picture for custom themes or as a background you can move and zoom it to crop the part you want, rotate and mirror it, and change brightness, contrast and saturation.",
        ),
    ),
    UiChangelogEntry(
        version = "f0d19a1",
        ar = listOf(
            "بطاقة «ثيمات مخصصة» في المظهر صارت أكبر بصورة خلفية وحافة بيضاء وظل ناعم وأيقونة فرشاة كبيرة، وأُعيدت تسمية «الثيمات» إلى «الثيمات الجاهزة» و«ثيمات جاهزة:» إلى «قوالب جاهزة:».",
        ),
        en = listOf(
            "The «Custom themes» card in Appearance is bigger, with a picture background, a white rim, a soft shadow and a large brush icon; «Themes» is now «Ready themes» and «Ready-made themes:» is «Ready templates:».",
        ),
    ),
    UiChangelogEntry(
        version = "ab4be81",
        ar = listOf(
            "ثيمات مخصصة (قسم جديد في المظهر): اختر صورة لخلفية لوحة المفاتيح ولأزرار الحروف والأرقام ولأزرار تبديل الأرقام والرموز والإدخال والمسح وتغيير اللغة والمسافة والشفت، واختر لون الحروف أبيض أو أسود.",
            "تُحفظ الثيمات المخصصة كبطاقات فيها زر تعديل وزر حذف، ولا يعمل معها ثيم الصورة أو القوالب الجاهزة في الوقت نفسه.",
        ),
        en = listOf(
            "Custom themes (new section in Appearance): pick a picture for the keyboard background and for the letter and number keys, the numbers/symbols switch, enter, delete, language, space and shift keys, and choose white or black letters.",
            "Custom themes are saved as cards with edit and delete buttons; only one of custom theme, picture theme and ready-made theme is active at a time.",
        ),
    ),
    UiChangelogEntry(
        version = "0926940",
        ar = listOf(
            "إزالة الثيم الأحمر من الثيمات الجاهزة.",
        ),
        en = listOf(
            "The red theme was removed from the ready themes.",
        ),
    ),
    UiChangelogEntry(
        version = "d8160e8",
        ar = listOf(
            "إخفاء قسم «الإضافات والملحقات» من الإعدادات الرئيسية.",
        ),
        en = listOf(
            "The Extensions section is hidden from the main settings.",
        ),
    ),
    UiChangelogEntry(
        version = "c4c9f88",
        ar = listOf(
            "عند الضغط على «نسخ احتياطي» تظهر رسالة تتيح لك إضافة كلمة مرور للنسخة أو إنشاءها بدون كلمة مرور، مع تحذير بأن النسخة قد تحتوي على معلومات حساسة للغاية.",
            "خيار «الملفات المحلية» صار هو المرتبط باختيار مجلد الحفظ، وتختفي بطاقة المسار عند اختيار «عبر ميزة المشاركة».",
        ),
        en = listOf(
            "Pressing Back up now asks whether to protect the backup with a password or to create it without one, with a warning that it may contain highly sensitive information.",
            "The Local files option is now the one tied to the chosen save folder, and the folder card is hidden when Via share is selected.",
        ),
    ),
    UiChangelogEntry(
        version = "cdeb205",
        ar = listOf(
            "في النسخ الاحتياطي: يمكنك الآن اختيار مجلد في ذاكرة الهاتف أو بطاقة الذاكرة ليُحفظ فيه الملف مباشرة.",
            "نتيجة النسخ الاحتياطي والاستعادة (نجاح أو فشل) صارت تظهر في بطاقة واضحة بدل الإشعار الصغير.",
        ),
        en = listOf(
            "Backup: you can now choose a folder in the phone storage or on the memory card and the file is saved there directly.",
            "The result of a backup or restore (success or failure) now appears in a clear card instead of a small notice.",
        ),
    ),
    UiChangelogEntry(
        version = "2dff2bc",
        ar = listOf(
            "تم تحسين ميزة تخصيص المفاتيح: يمكنك الآن دمج أكثر من مفتاح في زر واحد أو نقل عناصر القائمة المنبثقة من مفتاح إلى آخر، مع حقل إسقاط يعمل كطاولة لمساعدتك على نقل العناصر.",
            "تم تحسين طريقة الإدخال في المحفظة عند إدخال بطاقة جديدة أو حساب جديد.",
            "إصلاح: لم تعد الاقتراحات تعمل بعد إيقاف زر الاقتراحات.",
            "قسم «أخرى» في الإعدادات صار اسمه «التفضيلات».",
        ),
        en = listOf(
            "Key customization improved: you can now merge more than one key into a single key or move long-press items from one key to another, with a drop area that works as a table to help you move items.",
            "Improved how data is entered in the wallet when adding a new card or a new login.",
            "Fix: word suggestions no longer keep working after the suggestions button is turned off.",
            "The \"Other\" section in Settings is now called \"Preferences\".",
        ),
    ),
    UiChangelogEntry(
        version = "d544493",
        ar = listOf(
            "قسم جديد في القائمة الرئيسية: النسخ الاحتياطي والاستعادة (نُقل من إعدادات «أخرى»).",
            "النسخة الاحتياطية صارت ملفًا واحدًا مشفّرًا بكلمة سر تشمل الإعدادات ولوحات المفاتيح والثيمات وسجل الحافظة والمحفظة (البطاقات ومفاتيح المرور). نُقل نسخ المحفظة من إعدادات المحفظة إلى هذا القسم.",
            "الاستعادة تفتح الملف بكلمة السر وتضيف المحفظة فقط (دون حذف)، وتقبل أيضًا ملفات المحفظة القديمة (.uikb) والنسخ القديمة غير المشفّرة.",
            "خيارات النسخ والاستعادة صارت بطاقات مجمّعة مثل باقي الإعدادات.",
        ),
        en = listOf(
            "New main-menu section: Back up & Restore (moved out of Settings > Other).",
            "A backup is now one file encrypted with a password; it holds settings, keyboards, themes, clipboard history and the wallet (cards and passkeys). The wallet backup moved from the wallet settings to this section.",
            "Restore opens the file with the password and only ADDS the wallet (nothing is deleted); old wallet files (.uikb) and old unencrypted backups are still accepted.",
            "The backup and restore options are grouped cards like the other settings.",
        ),
    ),
    UiChangelogEntry(
        version = "0b84c3b",
        ar = listOf(
            "تخصيص المفاتيح: تظهر أيقونة ترس صغيرة في الركن السفلي الأيسر من كل زر تم تعديله (رموز مضافة أو محذوفة، إخفاء، دمج، ألوان) وكذلك الزر الذي دُمج فيه حرف، لتعرف الأزرار المعدّلة.",
        ),
        en = listOf(
            "Key customization: a small gear appears in the bottom-left corner of every key the user changed (added or removed popup items, hidden, merged, colors) and of a key that received a merged letter.",
        ),
    ),
    UiChangelogEntry(
        version = "7c862ba",
        ar = listOf(
            "نافذة إضافة بطاقة: تاريخ الانتهاء صار حقلين (شهر وسنة) بتلميح في كل حقل، ورقم البطاقة والشهر والسنة تقبل الأرقام فقط (الشهر لا يتجاوز 12).",
        ),
        en = listOf(
            "Add-card dialog: the expiry date is now two fields (month and year) with a hint each; the card number, month and year accept digits only (month up to 12).",
        ),
    ),
    UiChangelogEntry(
        version = "0a0ed82",
        ar = listOf(
            "إصلاح الصفحة البيضاء في تخصيص المفاتيح عند أول فتح بعد تشغيل التطبيق: تنتظر الصفحة تجهز فهرس التخطيطات ثم تبني لوحة المفاتيح، وتظهر دائرة تحميل أثناء ذلك.",
            "قص صف عناصر القائمة المنبثقة صار مستدير الزوايا عند الطرفين بدل الزوايا الحادة.",
        ),
        en = listOf(
            "Fixed the blank page in Key customization on the first open after the app starts: the page waits for the layout index and then builds the keyboard, with a loading spinner meanwhile.",
            "The items row is now cut with rounded corners at both ends instead of sharp ones.",
        ),
    ),
    UiChangelogEntry(
        version = "b8b7e54",
        ar = listOf(
            "تخصيص المفاتيح: زر حفظ على شكل حبة في أعلى اليسار. التعديلات تبقى في مسودة ولا تُحفظ إلا بالضغط عليه، والمعاينة تعرض المسودة فورًا.",
            "عند الرجوع مع تغييرات غير محفوظة يظهر سؤال: حفظ أو تجاهل أو إلغاء.",
            "أسهم على جانبي صف عناصر القائمة المنبثقة تشير إلى وجود عناصر أخرى (تظهر عند وجود أكثر من 4 عناصر).",
            "إصلاح موضع العنصر المسحوب ليكون تحت الإصبع مباشرة.",
        ),
        en = listOf(
            "Key customization: a pill-shaped Save button at the top left. Changes stay in a draft until it is pressed, and the preview shows the draft at once.",
            "Going back with unsaved changes asks: Save, Discard or Cancel.",
            "Arrows on both sides of the long-press items row show that there are more items (shown when there are more than 4).",
            "Fixed the position of the dragged item so that it is right under the finger.",
        ),
    ),
    UiChangelogEntry(
        version = "a6d0eb7",
        ar = listOf(
            "لوحة الأرقام (رقمي): ترتيب الأرقام صار 1 2 3 / 4 5 6 / 7 8 9 من اليسار إلى اليمين، والصف الأخير كما هو.",
        ),
        en = listOf(
            "Numeric pad: the digits are now 1 2 3 / 4 5 6 / 7 8 9 from left to right; the last row is unchanged.",
        ),
    ),
    UiChangelogEntry(
        version = "9f5fa89",
        ar = listOf(
            "صف عناصر القائمة المنبثقة في تخصيص المفاتيح يعرض أربعة عناصر فقط والباقي بالسحب الجانبي.",
            "إصلاح موضع العنصر المسحوب: صار تحت الإصبع مباشرة بدل أن يظهر بعيدًا عنه.",
        ),
        en = listOf(
            "The row of long-press items in Key customization shows four items only, the rest by swiping sideways.",
            "Fixed the position of the dragged item: it is now right under the finger instead of far away from it.",
        ),
    ),
    UiChangelogEntry(
        version = "46324cd",
        ar = listOf(
            "في تخصيص المفاتيح: المستطيل المنقط صار تحت لوحة المفاتيح مباشرة، وتحته اسم المفتاح ثم صف المربعات الصغيرة (40dp) فوق معاينة الحرف.",
            "معاينة الحرف تُرسم مثل المفتاح الفعلي (الحجم والثيم والزوايا والخط والألوان) وأكبر منه بنسبة 60%.",
            "إصلاح اتجاه السحب: العنصر المسحوب صار يتبع الإصبع يمينًا ويسارًا في الواجهة العربية.",
        ),
        en = listOf(
            "Key customization: the dashed tray is now directly under the keyboard, followed by the key name, the row of small squares (40dp) and the key preview.",
            "The key preview is drawn like the real key (size, theme, corners, font, colors) and 60% bigger.",
            "Fixed the drag direction: the dragged item follows the finger left and right in the Arabic layout.",
        ),
    ),
    UiChangelogEntry(
        version = "8abefe2",
        ar = listOf(
            "في تخصيص المفاتيح: تحت اسم المفتاح المختار صف مربعات صغيرة لعناصر قائمته المنبثقة (أربعة ظاهرة والباقي بالسحب جانبيًا) ثم مربع كبير للمفتاح نفسه.",
            "اضغط مطولًا على عنصر واسحبه إلى المستطيل المنقط ليخرج من مفتاحه ويبقى محفوظًا فيه، ثم اسحبه من هناك إلى مفتاح آخر. زر ✕ يحذفه نهائيًا.",
            "الحروف المدموجة تظهر بعلامة صغيرة ولا تُسحب (تُلغى بزر إلغاء الدمج). التعديل يُحفظ لكل مفتاح فيسري في كل لغة فيها هذا المفتاح.",
            "أُزيلت خلفية لوحة المفاتيح من المعاينة، ونُقل زر إعادة ضبط كل المفاتيح إلى نهاية الصفحة، وحُذف الحرف بجوار \"المفتاح:\".",
        ),
        en = listOf(
            "Key customization: under the selected key there is a row of small squares for its long-press items (four visible, the rest by swiping sideways) and a big square for the key itself.",
            "Long-press an item and drag it into the dashed rectangle: it leaves its key and stays saved there, then drag it from there into another key. The ✕ deletes it for good.",
            "Merged letters show a small mark and can not be dragged (use undo merge). The change is stored per key, so it applies in every language that has the key.",
            "The keyboard window background was removed from the preview, Reset all keys moved to the end of the page, and the letter next to \"Key:\" was removed.",
        ),
    ),
    UiChangelogEntry(
        version = "adce5e8",
        ar = listOf(
            "معاينة المفاتيح في صفحة تخصيص المفاتيح صارت لوحة المفاتيح الفعلية بنفس المقاسات والثيم والخط، وهي ثابتة في الأعلى.",
            "المفاتيح المخفية والمدموجة تظهر في المعاينة بشكل باهت مع خط عليها، وتبقى قابلة للاختيار.",
            "الجزء السفلي فقط (أدوات التعديل) هو الذي يتحرك عند التمرير.",
        ),
        en = listOf(
            "The key preview in Key customization is now the real keyboard (same sizes, theme and font), fixed at the top.",
            "Removed and merged keys are shown dimmed with a line through them and can still be selected.",
            "Only the lower part (the editing tools) scrolls.",
        ),
    ),
    UiChangelogEntry(
        version = "35a4e01",
        ar = listOf(
            "نسخة احتياطية مشفّرة للمحفظة: تصدير واستيراد البطاقات وبيانات الدخول والصور بملف واحد محميّ بكلمة سر تختارها.",
            "الاستيراد يضيف فقط ما ليس موجودًا، ولا يحذف شيئًا.",
            "شريط حفظ بيانات الدخول صار واضحًا في الثيمات الفاتحة والداكنة.",
        ),
        en = listOf(
            "Encrypted wallet backup: export and import cards, logins and pictures in one file protected by a password you choose.",
            "Import only adds what is missing and never removes anything.",
            "The save-login bar is now readable in light and dark themes.",
        ),
    ),
    UiChangelogEntry(
        version = "8c44d16",
        ar = listOf(
            "حفظ بيانات الدخول في المحفظة: بعد كتابة اسم المستخدم (إيميل أو رقم جوال أو أي اسم) وكلمة المرور، يسألك الكيبورد إن كنت تريد حفظها.",
            "عند الموافقة تكتب اسم الموقع، ثم تؤكد بالبصمة، فتُحفظ مشفّرة في \"مفاتيح المرور\" داخل المحفظة.",
            "إن كان الحساب محفوظًا بكلمة مرور مختلفة، يسألك الكيبورد إن كنت تريد تحديثها.",
            "يمكنك إيقاف الميزة من إعدادات المحفظة، ولا تعمل في وضع التخفي.",
        ),
        en = listOf(
            "Saving logins to the wallet: after you type a user name (an e-mail, a phone number or any name) and a password, the keyboard asks whether to save them.",
            "If you agree, you type the site name and confirm with the fingerprint, and the login is saved encrypted in \"Passkeys\" inside the wallet.",
            "If the account is already saved with a different password, the keyboard asks whether to update it.",
            "You can switch the feature off in the wallet settings, and it never works in incognito mode.",
        ),
    ),
    UiChangelogEntry(
        version = "1557635",
        ar = listOf(
            "يمكنك الان دمج عدة حروف في مفتاح واحد في قائمة تخطيط لوحة المفاتيح.",
        ),
        en = listOf(
            "You can now merge several letters into one key from the keyboard layout menu.",
        ),
    ),
    UiChangelogEntry(
        version = "121387b",
        ar = listOf(
            "تصميم جديد للإعدادات: بطاقات مجمّعة، وقوائم وسلايدرات تفتح تحت الخيار.",
            "خيار جديد لحجم رموز الإيموجي بخمسة مستويات.",
            "تحسين موثوقية التنبؤ بالكلمات، خاصة في بعض التطبيقات مثل جيميناي.",
        ),
        en = listOf(
            "New settings design: grouped cards, and lists and sliders that open under the option.",
            "New option for the emoji size with five levels.",
            "Better reliability of word suggestions, especially in some apps such as Gemini.",
        ),
    ),
    UiChangelogEntry(
        version = "21d8a52",
        ar = listOf(
            "الآن يمكنك تعديل قائمة الشعار مباشرة عن طريق الضغط المطول على الأزرار.",
        ),
        en = listOf(
            "You can now edit the logo menu directly by long-pressing the buttons.",
        ),
    ),
    UiChangelogEntry(
        version = "2427089",
        ar = listOf(
            "تم إضافة ميزة حفظ بطاقات ومفاتيح المرور لتسهيل الشراء أونلاين أو تسجيل الدخول بسرعة.",
            "يمكنك الوصول الي الاختصار في قائمة زر الشعار او بالضغط المطول علي زر النقطه",
            "يمكنك إضافة بيانات بطاقاتك الائتمانية.",
            "يمكنك إضافة اسم المستخدم وكلمة المرور الخاصة بموقع ما.",
            "يمكنك إضافة صورة خاصة لكل بطاقة ليسهل تمييزها.",
            "ملاحظة المطور: طبعاً يا عزيزي البيانات كلها بتتحفظ وتتشفر محلياً على جهازك والتطبيق ملوش أي وصول لشبكة الإنترنت، ولكن للأمان إياك إنك تحفظ رمز CVV هنا، احفظها في دماغك بس، دماغك مش بتتهكر (إلا من مراتك طبعاً).",
        ),
        en = listOf(
            "Added saving of cards and passkeys to make buying online or signing in quick.",
            "You can reach the shortcut from the logo button menu or by long-pressing the period key.",
            "You can add your credit card details.",
            "You can add the username and password of a website.",
            "You can add a picture to each card so it is easy to tell apart.",
            "Developer's note: of course, all the data is saved and encrypted locally on your device and the app has no access to the internet. But for safety, never save the CVV code here; keep it in your head only. Your head cannot be hacked (except by your wife, of course).",
        ),
    ),
    UiChangelogEntry(
        version = "ce4458f",
        ar = listOf(
            "حذف الكلمة الخاطئة من الاقتراحات: اضغط على الكلمة في شريط الاقتراحات 3 ثوانٍ متواصلة فتهتز وتُحذف، ولا تُقترح مرة أخرى. زر «مسح ما تعلّمه الكيبورد» يعيدها.",
        ),
        en = listOf(
            "Remove a wrong word from the suggestions: hold it in the suggestion bar for 3 seconds; it vibrates, is removed and is never suggested again. The \"clear learned data\" button brings it back.",
        ),
    ),
    UiChangelogEntry(
        version = "e8d8e3e",
        ar = listOf(
            "تحسين التنبؤ بالكلمات: قوائم الكلمة التالية تُبنى الآن أيضاً من نصوص حوار (ترجمات الأفلام) فتقترب من الكلام اليومي.",
            "الإكمال أثناء الكتابة يراعي الكلمة السابقة: ما يأتي عادة بعدها يظهر أولاً.",
            "التعلّم: الكلمات التي كتبتها مؤخراً تتقدم على القديمة، والكلمة التي تختارها من الاقتراحات تُحسب مرتين.",
        ),
        en = listOf(
            "Better word prediction: the next-word lists are now also built from dialogue text (movie subtitles), closer to everyday speech.",
            "Completion while typing uses the previous word: what usually follows it comes first.",
            "Learning: recently typed words rank above old ones, and a word picked from the suggestions counts twice.",
        ),
    ),
    UiChangelogEntry(
        version = "a2ffc90",
        ar = listOf(
            "خيار «حواف النوافذ المنبثقة» في الإعدادات > لوحة المفاتيح: يتحكم في انحناء النافذة التي تظهر عند الضغط على الحرف أو الضغط المطوّل، من 0% إلى 100%، ويمكن إعادته لما يحدده الثيم.",
        ),
        en = listOf(
            "\"Popup corners\" in Settings > Keyboard: controls the roundness of the popup that shows when you press or long-press a key, from 0% to 100%, with a reset to the theme.",
        ),
    ),
    UiChangelogEntry(
        version = "f12f127",
        ar = listOf(
            "الإدخال الصوتي المدمج: يظهر شريط استماع بحبة خضراء نابضة، والضغط عليها يوقف الاستماع مؤقتاً ويكمله، والسهم يخرج من الوضع. يُفعَّل من الإعدادات > لوحة المفاتيح > «تفعيل الإدخال الصوتي المدمج»، وعند إيقافه يعود الزر للطريقة القديمة. يطلب إذن الميكروفون مرة واحدة.",
        ),
        en = listOf(
            "Built-in voice typing: a listening bar with a pulsing green pill; tap it to pause or continue, and the arrow leaves the mode. Turn it on in Settings > Keyboard > \"Enable built-in voice typing\"; when off, the button keeps the old way. Asks for the microphone permission once.",
        ),
    ),
    UiChangelogEntry(
        version = "c14e646",
        ar = listOf(
            "خيار «ترتيب أزرار الاختصارات» في إعدادات الشريط الذكي: تختار أي أزرار تظهر (الشعار، اللغة، زر 1، زر 2، الإخفاء) وتتقاسم الأزرار المتبقية المسافة مع فواصل بينها.",
            "اسم إيماءة التبديل في شريط المسافة صار «تبديل اللغة (التالية/السابقة)».",
        ),
        en = listOf(
            "\"Shortcut buttons order\" in the smartbar settings: choose which buttons show (logo, language, button 1, button 2, hide); the remaining buttons share the space with dividers.",
            "The space bar swipe action is now named \"Switch language (next/previous)\".",
        ),
    ),
    UiChangelogEntry(
        version = "6670c7a",
        ar = listOf(
            "خيار جديد «حجم تلميحات الرموز» في الإعدادات > لوحة المفاتيح: شريطان من 1 إلى 10 للتحكم في حجم التلميحات الصغيرة أعلى الأزرار وفي تلاشيها (القيمة الافتراضية 5).",
            "الأرقام فوق الأزرار وفي صف الأرقام إنجليزية، والرقم العربي يظهر بجانبها في قائمة الضغط المطوّل.",
        ),
        en = listOf(
            "New option \"Symbol hint size\" in Settings > Keyboard: two sliders from 1 to 10 for the size and the fade of the small hints on top of the keys (default 5).",
            "The digits above the keys and in the number row are western, and the Arabic digit shows next to them in the long-press popup.",
        ),
    ),
    UiChangelogEntry(
        version = "3044045",
        ar = listOf(
            "تأثير الزجاج المصنفر الحقيقي على القوائم المنبثقة من أزرار الشريط العلوي (صندوق اللغة والشعار) عند استخدام صورة كخلفية.",
        ),
        en = listOf(
            "Real frosted glass on the popup menus of the toolbar buttons (language box and logo) when a picture is used as the background.",
        ),
    ),
    UiChangelogEntry(
        version = "846c5e5",
        ar = listOf(
            "الصفحة الرئيسية للإعدادات: كل خيار في بطاقة بيضاء منفصلة بحواف دائرية، بدون خطوط فاصلة، مع سطر تفاصيل تحت كل عنوان.",
        ),
        en = listOf(
            "Settings home: each option is a separate rounded white card with no divider lines, and a detail line under each title.",
        ),
    ),
    UiChangelogEntry(
        version = "7fd573d",
        ar = listOf("الصفحة الرئيسية للإعدادات: الخطوط الفاصلة بين الخيارات صارت أخف مرة أخرى بنسبة 50٪."),
        en = listOf("Settings home: the dividers between the options are faded by another 50%."),
    ),
    UiChangelogEntry(
        version = "c0ef210",
        ar = listOf(
            "تصحيح الكلمات أثناء الكتابة: الكلمة غير المعروفة (مثل «طعان» أو «tha») تظهر لها أقرب كلمة صحيحة في أول خانة، ثم الكلمة الأكثر استخدامًا لديك، ثم كلمة القاموس. وترتيب الاقتراحات من اليسار إلى اليمين.",
            "زر «إدخال صوتي» صار من أزرار الشريط العادية: يظهر في قائمة الشعار، ويمكن تغيير ترتيبه أو إخفاؤه من الإعدادات ← الشريط الذكي ← أزرار الشريط.",
            "الصفحة الرئيسية للإعدادات: الخطوط الفاصلة بين الخيارات صارت أخف بنسبة 50٪.",
        ),
        en = listOf(
            "Typo correction while typing: an unknown word (like «tha») gets the closest correct word in the first slot, then your most used word, then the word list suggestion. Suggestions run from left to right.",
            "«Voice input» is now a normal toolbar button: it shows in the logo menu and can be moved or hidden in Settings > Smartbar > Toolbar buttons.",
            "Settings home: the dividers between the options are 50% more transparent.",
        ),
    ),
    UiChangelogEntry(
        version = "05cea6d",
        ar = listOf(
            "تم اجراء مراجعه وتصحيح اخطاء هذه النسخه بواسطة السيد الكبير الرهيب وليد ابوطبنجه ابن عزبه زنكت البار.....واهي كلها بترزق",
        ),
        en = listOf(
            "This version was reviewed and debugged by the Great and Terrible Mr. Waleed Abu Tabanja, son of Ezbet Zankat al-Bar..... and it's all just making a living.",
        ),
    ),
    UiChangelogEntry(
        version = "97f9051",
        ar = listOf(
            "اللغتان الإنجليزية والعربية موجودتان في «اللغات والتخطيطات» من أول تشغيل، بدون الحاجة لإضافتهما.",
        ),
        en = listOf(
            "English and Arabic are in \"Languages & layouts\" from the first start, with no need to add them.",
        ),
    ),
    UiChangelogEntry(
        version = "8078825",
        ar = listOf(
            "قاموس أكبر للاقتراحات: نحو 150 ألف كلمة عربية و100 ألف إنجليزية بدل 50 ألفاً، مع حذف الكلمات النادرة جداً والمكتوبة بأخطاء.",
        ),
        en = listOf(
            "Bigger suggestion dictionary: about 150k Arabic and 100k English words instead of 50k, with very rare and misspelled words removed.",
        ),
    ),
    UiChangelogEntry(
        version = "9a2fe6f",
        ar = listOf(
            "تخطيط جديد للصفحة الرئيسية للإعدادات: خلفية فاتحة، وعنوان الترحيب في الأعلى، والخيارات داخل لوحة واحدة بحواف علوية دائرية يفصل بينها خطوط رفيعة.",
        ),
        en = listOf(
            "New settings home layout: a light page, the welcome title on top, and all options in one sheet with rounded top corners and thin dividers.",
        ),
    ),
    UiChangelogEntry(
        version = "c5822c9",
        ar = listOf(
            "القائمة المنبثقة عند الضغط المطوّل على الحروف: خطوط فاصلة رفيعة بين الحروف (وبين الصفوف إن كانت أكثر من صف).",
        ),
        en = listOf(
            "Long-press popup: thin divider lines between the characters (and between rows when there is more than one).",
        ),
    ),
    UiChangelogEntry(
        version = "d257984",
        ar = listOf(
            "تخطيط جديد للصفحة الرئيسية للإعدادات: بطاقة ترحيب أضيق في الأعلى («مرحبا بكم في» ثم «UI Keyboard») وتحتها بقية الخيارات في بطاقات نصف دائرية بلون سماوي فاتح.",
        ),
        en = listOf(
            "New settings home layout: a narrower welcome card on top (\"Welcome to\" then \"UI Keyboard\") with the other options below in light cyan pill cards.",
        ),
    ),
    UiChangelogEntry(
        version = "bcd96d5",
        ar = listOf(
            "أيقونة جديدة للإعدادات (ترس بحواف ناعمة) تحل محل القديمة في قائمة اللغة وقائمة الإجراءات وإعدادات أزرار الشريط.",
        ),
        en = listOf(
            "New settings icon (a soft-edged gear) replaces the old one in the language menu, the actions panel and the toolbar buttons settings.",
        ),
    ),
    UiChangelogEntry(
        version = "370a4b6",
        ar = listOf(
            "الصفحة الرئيسية للإعدادات: كل خيار داخل بطاقة بحواف نصف دائرية، وخط القائمة أكبر بنسبة 35%.",
        ),
        en = listOf(
            "Settings home page: every option is in a pill-shaped card, and the menu text is 35% larger.",
        ),
    ),
    UiChangelogEntry(
        version = "33544a8",
        ar = listOf(
            "زر الإدخال صار أخضر افتراضياً بنفس درجة مفتاح الاقتراحات (إذا لم تختر ثيماً).",
            "الأخضر الجديد أُضيف أول خيار في لوحة «اللون الثانوي للإعدادات» ولوحة ألوان تخصيص المفاتيح.",
            "إصلاح: مفتاح تشغيل الاقتراحات يظهر في كل اللغات، والاختيار من الاقتراحات يستبدل الكلمة كاملة.",
        ),
        en = listOf(
            "The enter key is now green by default, the same shade as the suggestions key (when no theme is chosen).",
            "The new green is the first choice in the settings accent colour and key customization palettes.",
            "Fix: the suggestions key shows in every language, and choosing a suggestion replaces the whole word.",
        ),
    ),
    UiChangelogEntry(
        version = "0d31700",
        ar = listOf(
            "توقّع الكلمة التالية صار يعتمد على آخر كلمتين وليس كلمة واحدة، مما يجعل الاقتراحات أدق.",
            "قوائم جاهزة (نحو 20 ألف ثلاثية عربية و15 ألف إنجليزية) والكيبورد يتعلّم الثلاثيات من كتابتك أيضاً.",
        ),
        en = listOf(
            "Next-word prediction now uses the last two words instead of one, so suggestions are more accurate.",
            "Bundled lists (about 20k Arabic and 15k English word triples), and the keyboard learns triples from your typing too.",
        ),
    ),
    UiChangelogEntry(
        version = "b98113d",
        ar = listOf(
            "زر جديد في الصف السفلي بدل زر الفاصلة (أيقونة الخط A): يشغّل الاقتراحات ويوقفها، ويصبح أخضر عندما تكون مشغّلة.",
            "الفاصلة انتقلت إلى زر النقطة: اضغط مطولاً على النقطة لكتابتها.",
        ),
        en = listOf(
            "New key in the bottom row replacing the comma key (the font \"A\" icon): turns suggestions on and off, and is green while they are on.",
            "The comma moved to the period key: long-press the period to type it.",
        ),
    ),
    UiChangelogEntry(
        version = "aff7b21",
        ar = listOf(
            "توقّع الكلمة التالية من أول استعمال: قائمة أزواج كلمات خفيفة (نحو 50 ألف زوج عربي و30 ألف إنجليزي) تُحسب وقت البناء من ويكيبيديا، فتقلّ اللهجات. ما تتعلمه من كتابتك يظهر قبلها.",
        ),
        en = listOf(
            "Next-word suggestions from the first use: a light word-pair list (about 50k Arabic and 30k English pairs) built from Wikipedia at build time, so dialects are mostly left out. What you type yourself shows first.",
        ),
    ),
    UiChangelogEntry(
        version = "d3224a7",
        ar = listOf(
            "إصلاح: تغيير اللغة وأنت في لوحة الأرقام أو الرموز يبقيك في نفس اللوحة بدل الرجوع إلى لوحة الأحرف.",
        ),
        en = listOf(
            "Fix: switching language while on the numeric or symbols panel now keeps you on that panel instead of going back to letters.",
        ),
    ),
    UiChangelogEntry(
        version = "2bc0424",
        ar = listOf(
            "عند الضغط على كلمة من الاقتراحات تُضاف مسافة بعدها تلقائياً، وتظهر مباشرة اقتراحات الكلمة التالية.",
        ),
        en = listOf(
            "Tapping a suggested word now adds a space after it automatically, and next-word suggestions appear right away.",
        ),
    ),
    UiChangelogEntry(
        version = "0cccaed",
        ar = listOf(
            "اقتراحات الكلمات (الدفعة الثانية): الكيبورد يتعلّم الكلمات التي تكتبها ويقترحها أولاً، ويتوقّع الكلمة التالية بعد المسافة.",
            "التعلّم يبقى على جوالك فقط، ويتوقف في الوضع المخفي وحقول كلمات المرور.",
            "زر جديد في إعدادات الكتابة «مسح ما تعلّمه الكيبورد».",
        ),
        en = listOf(
            "Word suggestions (batch 2): the keyboard learns the words you type, suggests them first, and predicts the next word after a space.",
            "Learning stays on your phone only, and is off in incognito mode and password fields.",
            "New button in Typing settings: \"Clear what the keyboard learned\".",
        ),
    ),
    UiChangelogEntry(
        version = "70da520",
        ar = listOf(
            "إصلاح: إعداد «حجم نص الاقتراحات» يغيّر الآن حجم الكلمات المعروضة في شريط الأدوات.",
        ),
        en = listOf(
            "Fix: the \"suggestion text size\" setting now changes the size of the words shown in the toolbar.",
        ),
    ),
    UiChangelogEntry(
        version = "0f689c3",
        ar = listOf(
            "اقتراحات الكلمات (الدفعة الأولى): قاموس عربي وإنجليزي، وأثناء الكتابة تظهر في شريط الاقتراحات كلمات تكمل ما كتبته (الأكثر شيوعاً أولاً). في العربية لا يهم التشكيل ولا شكل الألف أو الهمزة.",
            "قوائم الكلمات تُنزَّل وقت بناء التطبيق من مشروع FrequencyWords (ترخيص CC BY-SA 4.0)، ومصدرها مذكور في «حول».",
        ),
        en = listOf(
            "Word suggestions (batch 1): Arabic and English dictionaries; while typing, the suggestion bar completes the word you are typing (most frequent first). In Arabic, diacritics and alef/hamza forms are ignored.",
            "The word lists are downloaded when the app is built from the FrequencyWords project (CC BY-SA 4.0); the source is credited in About.",
        ),
    ),
    UiChangelogEntry(
        version = "b4c24a9",
        ar = listOf(
            "قائمة اللغة: أيقونة بجانب نص كل خيار (على يمينه): كرة أرضية للغات، لوحة أرقام للأرقام، # للرموز، لوحة ألوان للثيمات، وترس للإعدادات.",
        ),
        en = listOf(
            "Language menu: an icon right next to the text of each entry (on its right): globe for languages, dialpad for numbers, # for symbols, palette for themes and a gear for settings.",
        ),
    ),
    UiChangelogEntry(
        version = "57911db",
        ar = listOf(
            "خيار «الثيمات» انتقل من القائمة المنسدلة للزرين ١ و٢ إلى قائمة اللغة، بين «الرموز» و«الإعدادات».",
        ),
        en = listOf(
            "\"Themes\" moved from the dropdown of buttons 1 and 2 to the language menu, between \"Symbols\" and \"Settings\".",
        ),
    ),
    UiChangelogEntry(
        version = "016a2b8",
        ar = listOf(
            "أيقونات جديدة للقائمة المنسدلة من الزرين ١ و٢ (الإيموجي، تعديل النص، الحافظة، الإدخال الصوتي) وللزرين نفسيهما في الشريط، وأيقونة جديدة لزر إخفاء اللوحة.",
        ),
        en = listOf(
            "New icons for the dropdown of buttons 1 and 2 (emoji, edit text, clipboard, voice input) and for the two buttons themselves in the bar, and a new icon for the hide-keyboard button.",
        ),
    ),
    UiChangelogEntry(
        version = "48eaaba",
        ar = listOf(
            "إضافة «الثيمات» (بأيقونة لوحة الألوان) إلى القائمة المنسدلة للزرين ١ و٢، وإلى لوحة الأدوات، وإلى قائمة أزرار شريط الأدوات في الإعدادات للتحكم بموضعها. الضغط عليها يفتح الإعدادات على قسم المظهر.",
        ),
        en = listOf(
            "Added \"Themes\" (color-palette icon) to the dropdown of buttons 1 and 2, to the actions panel and to the toolbar buttons setting (so its position can be changed). Tapping it opens Settings on the Appearance section.",
        ),
    ),
    UiChangelogEntry(
        version = "9d227a5",
        ar = listOf("ظل متدرج تحت شريط الأدوات عند اختيار صورة كخلفية، يتلاشى في المنطقة الفاصلة بين الشريط والمفاتيح."),
        en = listOf("A soft gradient shadow under the toolbar when a background picture is used, fading out in the gap between the toolbar and the keys."),
    ),
    UiChangelogEntry(
        version = "e4b5dc7",
        ar = listOf(
            "عند اختيار صورة كخلفية: خلفية المفاتيح ضبابية (زجاج مصنفر) تظهر الجزء الذي خلف كل زر، في الحروف ولوحة تعديل النص ولوحة الأرقام.",
            "النوافذ المنبثقة للحروف صارت تتبع الثيم (ضبابية مع الصورة، وبلون الثيم مع الثيمات الجاهزة).",
            "إصلاح: مربع بلون مختلف حول الحرف داخل المفتاح عند اختيار صورة.",
        ),
        en = listOf(
            "With a background picture: key backgrounds are blurred (frosted glass) showing the part behind each key, on the letters keyboard, the edit-text panel and the numeric panel.",
            "Key popups now follow the theme (blurred over a picture, theme colors with ready-made themes).",
            "Fix: a square of a different color around the letter inside a key when a picture is chosen.",
        ),
    ),
    UiChangelogEntry(
        version = "cc3843b",
        ar = listOf(
            "قسم جديد «الثيمات» في الإعدادات > المظهر: اختيار صورة كخلفية للوحة، و18 ثيمًا جاهزًا (علامة ✓ على المستخدم)، وزر «إلغاء تطبيق الثيمات» للرجوع للافتراضي.",
        ),
        en = listOf(
            "New \"Themes\" section in Settings > Appearance: pick an image as keyboard background, 18 ready-made themes (✓ on the active one) and a button to cancel the theme and return to default.",
        ),
    ),
    UiChangelogEntry(
        version = "c1cdd76",
        ar = listOf("أيقونة الإيموجي في شريط الأدوات: حلقة سمكها 3dp مع العينين والفم والباقي فراغ."),
        en = listOf("Emoji icon in the toolbar: a 3dp ring with the eyes and mouth, the rest empty."),
    ),
    UiChangelogEntry(
        version = "e9c8c38",
        ar = listOf("إضافة زر «حواف المفاتيح» في إعدادات لوحة المفاتيح (تحت الإزاحة السفلية): نافذة بشريط يتحكم في انحناء حواف أزرار الحروف والأرقام والرموز ولوحتي تعديل النص والأرقام، مع إعادة الضبط حسب الثيم."),
        en = listOf("Added the «Key corners» button in Keyboard settings (below bottom offset): a dialog with a slider for the corner roundness of the letter, number and symbol keys and the edit-text and numeric panels, with a reset to the theme."),
    ),
    UiChangelogEntry(
        version = "340bab9",
        ar = listOf("القائمة المنسدلة من الزرين 1 و2: الخيار المحدد يكبر 110% مع حركة سلسة، وتبتعد الخيارات المجاورة للحفاظ على المسافات (الألوان كما هي)."),
        en = listOf("The menu opened from slot buttons 1 and 2: the selected option grows 110% with a smooth animation and neighbours move away to keep the gaps (colours unchanged)."),
    ),
    UiChangelogEntry(
        version = "a23832c",
        ar = listOf("خيار «حجم أيقونات شريط الأدوات» في إعدادات الشريط الذكي يتحكم الآن في حجم شعار لوحة المفاتيح وأيقونتي الزرين 1 و2 وزر الإخفاء (100% هو الحجم الحالي)."),
        en = listOf("The «Toolbar icon size» option in Smartbar settings now controls the keyboard logo, slot buttons 1 and 2 and the hide button (100% is the current size)."),
    ),
    UiChangelogEntry(
        version = "c63798e",
        ar = listOf("أيقونة التطبيق بدقة أعلى لتظهر أوضح في قائمة التطبيقات على الشاشات عالية الكثافة."),
        en = listOf("App icon at a higher resolution so it looks sharper in the app list on high-density screens."),
    ),
    UiChangelogEntry(
        version = "33c5e2a",
        ar = listOf("أيقونة التطبيق في قائمة التطبيقات: رُفعت دقتها إلى الضعف لإزالة الضبابية."),
        en = listOf("App icon in the launcher: resolution doubled to remove the blur."),
    ),
    UiChangelogEntry(
        version = "91cc23c",
        ar = listOf("لوحة تعديل النص: انقسم الزر الطويل إلى زر مسافة وزر إدخال، وزر الإدخال يُنفّذ إجراء الحقل (إرسال، بحث، سطر جديد…) ويتبع لون زر الإدخال في لوحة الأحرف."),
        en = listOf("Edit-text panel: the tall space key is now split into a space key and an enter key; enter runs the editor action and follows the enter key colour of the letters keyboard."),
    ),
    UiChangelogEntry(
        version = "fbd590f",
        ar = listOf("النافذة المنبثقة عند الضغط المطول على زر في لوحة الحروف أصبحت أكبر بنسبة 15%."),
        en = listOf("The popup shown when long-pressing a key on the letters keyboard is now 15% bigger."),
    ),
    UiChangelogEntry(
        version = "e5bef3d",
        ar = listOf("«سجل التغييرات» في «حول التطبيق» يفتح الآن نافذة داخل التطبيق بقائمة التعديلات لكل نسخة بدل فتح الموقع."),
        en = listOf("«Changelog» in About now opens an in-app dialog listing the changes per version instead of the website."),
    ),
    UiChangelogEntry(
        version = "d62894d",
        ar = listOf(
            "في ميزة «النص المنسوخ حديثًا»: تظهر أيقونة الهاتف عند نسخ رقم هاتف.",
            "أيقونة النسخ صارت بجوار النص (مجموعة واحدة في وسط الحبة) بدل طرف الحبة.",
        ),
        en = listOf(
            "Recently copied text: a phone icon is shown when a phone number is copied.",
            "The copy icon now sits next to the text as one centred group instead of at the edge of the chip.",
        ),
    ),
    UiChangelogEntry(
        version = "3d3fcf0",
        ar = listOf("شعار جديد (الدرع) في أقصى يسار الشريط، بلون واحد يتبع لون اللوحة (أسود أو أبيض)."),
        en = listOf("New shield logo at the far left of the toolbar, single colour following the panel colour."),
    ),
    UiChangelogEntry(
        version = "25c619c",
        ar = listOf("شاشة افتتاح جديدة: الشعار كبير وكامل في المنتصف، ثم اسم التطبيق، ثم «تم التطوير بواسطة» و«Khaled Yagami»."),
        en = listOf("New opening screen: large uncropped logo in the middle, app name, then the developer credit."),
    ),
    UiChangelogEntry(
        version = "0330b91",
        ar = listOf("أيقونة جديدة للتطبيق بخلفية شفافة وبلا قص."),
        en = listOf("New app icon with a transparent background and no cropping."),
    ),
    UiChangelogEntry(
        version = "6a96222",
        ar = listOf("إعدادات الحافظة: قسم «النص المنسوخ حديثًا» فيه مدة الضغط المطول لإخفاء الحبة (من 1 إلى 10 ثوانٍ، الافتراضي 3)."),
        en = listOf("Clipboard settings: «Recently copied text» group with the hold time to dismiss the chip (1-10 s, default 3)."),
    ),
    UiChangelogEntry(
        version = "5d463b2",
        ar = listOf(
            "لوحة تعديل النص: زر الحذف (حرف واحد) لا يظهر باهتًا أبدًا.",
            "الضغط المطول على حبة النص المنسوخ يخفيها دون لصق.",
            "اتجاه أيقونة الحبة يتبع اتجاه النص، والنص الطويل يُقصّ من آخره فقط.",
        ),
        en = listOf(
            "Edit-text panel: the backspace key is never dimmed.",
            "Holding the recently copied chip dismisses it without pasting.",
            "The chip icon follows the text direction; long text is cut only at its end.",
        ),
    ),
    UiChangelogEntry(
        version = "01ad58a",
        ar = listOf(
            "إضافة ميزة «النص المنسوخ حديثًا»: حبة في الشريط بين الفاصلين تلصق النص بضغطة، ولها أولوية على اقتراحات الكلمات.",
            "خيار «الخط المستخدم» في المظهر: اختيار ملف خط (ttf/otf) مع معاينة وتكبير وتصغير وإعادة ضبط.",
            "لوحة الإيموجي: قائمة عمودية واحدة لكل الفئات، والتبويب النشط يتبع التمرير، والضغط على التبويب ينقلك لفئته.",
        ),
        en = listOf(
            "Recently copied text: a chip in the toolbar between the dividers pastes the text with one tap and has priority over word suggestions.",
            "«Keyboard font» in Appearance: pick a ttf/otf font with preview, size control and reset.",
            "Emoji panel: one vertical list for all categories, the active tab follows scrolling, tapping a tab scrolls to its category.",
        ),
    ),
    UiChangelogEntry(
        version = "1715d31",
        ar = listOf(
            "تغيير اسم التطبيق الظاهر إلى «UI Keyboard» في كل اللغات.",
            "قائمة اللغة: عرض 190dp، والعنصر المحدد يكبر 110% مع توهج وحركة سلسة وتحرك الجيران للحفاظ على المسافات.",
            "القوائم المنبثقة: أزرار 40dp وزوايا 6dp، وقائمة الأيقونات تبدأ من مكان الزر وتأخذ لون الثيم.",
            "خيار «تكرار المسافة» في الضغط المطول على المسافة (لوحة الحروف ولوحة تعديل النص).",
        ),
        en = listOf(
            "Visible app name changed to «UI Keyboard» in all languages.",
            "Language menu: 190dp wide, the selected item grows 110% with a glow and smooth animation, neighbours move to keep equal gaps.",
            "Popup menus: 40dp buttons and 6dp corners; the icon menu starts at the button and uses the theme colour.",
            "«Repeat space» option for long-pressing the space bar (letters keyboard and edit-text panel).",
        ),
    ),
    UiChangelogEntry(
        version = "7ac2ea2",
        ar = listOf(
            "تخصيص الأزرار: تظليل الزر المحدد، وملاءمة الأزرار للشاشة، وأدوات تعديل مضمّنة.",
            "لوحة تعديل النص: تعتيم المفاتيح التي لا يمكنها العمل (بلا تحديد أو بلا نص أو حافظة فارغة)، والأسهم وزر التحديد لا تُعتَّم.",
        ),
        en = listOf(
            "Key customization: selected key shading, keys fit the screen, inline editing tools.",
            "Edit-text panel: keys which cannot act are dimmed (no selection, no text, empty clipboard); arrows and select are never dimmed.",
        ),
    ),
    UiChangelogEntry(
        version = "1b2f9f5",
        ar = listOf(
            "زر الشعار يفتح لوحة قابلة للتمرير بكل إجراءات الشريط، وتتبع إعدادات أزرار الشريط (الترتيب والمخفي).",
            "الشريط: مقاس 140dp لصندوق اللغة، وفواصل، وأيقونات أكبر، وحجم الشريط لا يتبع إعداد ارتفاع الكيبورد.",
            "قائمة لأيقونات الميزات فوق الزر المضغوط، وأيقونة ميكروفون ولوحة تعديل نص جديدتان.",
        ),
        en = listOf(
            "The logo button opens a scrollable panel with all toolbar actions, following the toolbar button settings (order and hidden).",
            "Toolbar: 140dp language box, dividers, larger icons; the toolbar size no longer follows the keyboard height setting.",
            "Icon-only feature menu above the pressed button, new microphone and edit-text icons.",
        ),
    ),
    UiChangelogEntry(
        version = "5571516",
        ar = listOf(
            "أزرار الشريط قابلة للتخصيص (ضغطة وضغطة مطولة بقائمة).",
            "زر الإيموجي يفتح شاشة الإيموجي الأصلية، وإعادة فتح الكيبورد على الحروف بعد إغلاقه.",
        ),
        en = listOf(
            "Customizable toolbar slots (tap / long-press menu).",
            "The emoji button opens the original emoji screen; the keyboard reopens on letters after closing.",
        ),
    ),
    UiChangelogEntry(
        version = "63f8cc3",
        ar = listOf(
            "شريط أدوات جديد، وقائمة اللغة المنبثقة (على اليسار، ممتدة فوق الشريط وتحته).",
            "إضافة لوحة تعديل النص: تتحكم في مؤشر الكتابة ليتحرك في أي اتجاه، وتختار النص الذي تريد تحديده، مع نسخ وقص ولصق وبحث.",
            "إضافة لوحة الأرقام.",
        ),
        en = listOf(
            "New toolbar and the language popup menu (on the left, spanning above and below the toolbar).",
            "Added the edit-text panel: move the cursor in any direction and select the text you want, with copy, cut, paste and search.",
            "Added the numeric pad.",
        ),
    ),
    UiChangelogEntry(
        version = "dcc093f",
        ar = listOf(
            "الاسم الجديد وأيقونة التطبيق وقسم «حول المطور».",
            "إزالة أدوات المطور، وخيار حجم نص الاقتراحات.",
        ),
        en = listOf(
            "New app name and icon, and the «About the developer» section.",
            "Developer tools removed; suggestion text size option.",
        ),
    ),
    UiChangelogEntry(
        version = "7928141",
        ar = listOf("نقطة البداية: نسخة FlorisBoard v0.5.2 المستقرة مع تخصيص الشريط والأزرار."),
        en = listOf("Starting point: stable FlorisBoard v0.5.2 with toolbar and key customization."),
    ),
)

/** The changelog dialog opened from Settings > About > Changelog. */
@Composable
fun UiChangelogDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val isArabic = context.resources.configuration.locales[0].language == "ar"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringRes(R.string.about__changelog__title)) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(UiChangelogEntries) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringRes(R.string.ui__changelog__version, "v" to entry.version),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            for (line in if (isArabic) entry.ar else entry.en) {
                                Text(text = "• $line", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringRes(R.string.ui__changelog__close)) }
        },
    )
}
