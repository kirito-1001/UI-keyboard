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
 * NEW ENTRIES GO AT THE TOP OF [UiChangelogEntries] (newest first). The 89 per-commit cards were merged into
 * feature cards on 2026-12-20 (Khaled's own lines were kept word for word).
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
            "ميزة جديدة في المظهر: انعكاسات الضوء. حافة لامعة وتوهج في الزاوية العليا اليسرى لكل مفتاح، مع ظل ناعم ينزل من الحافتين العلوية واليسرى.",
            "يمكنك التحكم بالشدة وبإضاءة الحافة، واختيار اللون: تلقائي أو أزرق سماوي أو أسود أو أبيض أو ذهبي أو نحاسي أو قرمزي أو متعدد الألوان.",
            "الميزة مطفأة افتراضيًا.",
        ),
        en = listOf(
            "New in Appearance: Light reflections. A glossy rim and a glow in the upper left corner of every key, with a soft shadow falling from the top and left edges.",
            "You can control the strength and the edge light, and choose the colour: automatic, sky blue, black, white, gold, copper, crimson or multicolor.",
            "It is off by default.",
        ),
    ),
    UiChangelogEntry(
        version = "64bc7c0",
        ar = listOf(
            "تمت إضافة محرك ثيمات كامل، ويمكنك الآن تخصيص المظهر لكل من: خلفية لوحة المفاتيح، وأزرار الحروف والأرقام، وأزرار الوظائف، وأزرار تعديل النص، وأزرار لوحة الشعار.",
            "الثيمات المخصصة تُحفظ كبطاقات يمكنك تسميتها وتعديلها وحذفها، ولا يعمل معها ثيم الصورة أو الثيم الجاهز في الوقت نفسه.",
            "يمكنك اختيار صورة لزر التنبؤ بالكلمات (تظهر عند إيقافه) ولأزرار لوحة تعديل النص (تظهر في الزر المفعّل فقط).",
            "محرر الصور: حرّك الصورة وكبّرها لقص الجزء الذي تريده، وقم بتدويرها وقلبها، وغيّر السطوع والتباين والتشبّع.",
            "يمكنك إرسال الثيمات المخصصة واستقبالها ومشاركتها، أو إضافة ثيم من ذاكرة الهاتف.",
            "تظهر لوحة المفاتيح تحت البطاقات لمعاينة الثيم عند اختياره.",
            "تمت مراجعة التأثيرات البصرية للبطاقات في هذه النسخة عن طريق أم كرما وحموزة، ربنا يديها الصحة ويسترها على حتة العقل اللي باقية لها.",
        ),
        en = listOf(
            "A complete theme engine was added: you can now customize the keyboard background, the letter and digit keys, the function keys, the edit-text keys and the keys of the logo grid.",
            "Custom themes are saved as cards that you can name, edit and delete; they are not active at the same time as a picture theme or a ready theme.",
            "You can pick a picture for the word suggestions key (shown while it is off) and for the edit-text panel keys (shown only on enabled keys).",
            "Picture editor: move and zoom a picture to crop the part you want, rotate and mirror it, and change brightness, contrast and saturation.",
            "You can send, receive and share custom themes, or add a theme file from storage.",
            "The keyboard is shown under the cards so you can preview a theme when you pick it.",
        ),
    ),
    UiChangelogEntry(
        version = "d8160e8",
        ar = listOf(
            "تصميم جديد للإعدادات: صفحة رئيسية بخيارات في بطاقات مستديرة مع سطر تفاصيل تحت كل عنوان، وبطاقات مجمّعة، وقوائم وسلايدرات تفتح تحت الخيار.",
            "أيقونة إعدادات جديدة (ترس بحواف ناعمة).",
            "قسم «أخرى» صار اسمه «التفضيلات»، وقسم «الإضافات والملحقات» مخفي.",
            "اللغتان الإنجليزية والعربية موجودتان في «اللغات والتخطيطات» من أول تشغيل.",
        ),
        en = listOf(
            "New settings design: a home page with options in rounded cards and a detail line under each title, grouped cards, and lists and sliders that open under the option.",
            "New settings icon (a soft-edged gear).",
            "The \"Other\" section is now called \"Preferences\", and the Extensions section is hidden.",
            "English and Arabic are in \"Languages & layouts\" from the first start.",
        ),
    ),
    UiChangelogEntry(
        version = "c4c9f88",
        ar = listOf(
            "قسم جديد في القائمة الرئيسية: النسخ الاحتياطي والاستعادة.",
            "النسخة الاحتياطية تشمل الإعدادات والثيمات المخصصة وسجل الحافظة وقاعدة الكلمات المتعلَّمة والمحفظة (البطاقات ومفاتيح المرور).",
            "عند الضغط على «نسخ احتياطي» يمكنك حماية النسخة بكلمة مرور أو إنشاؤها بدون كلمة مرور، مع تحذير بأنها قد تحتوي على معلومات حساسة للغاية.",
            "يمكنك اختيار مجلد في ذاكرة الهاتف أو بطاقة الذاكرة ليُحفظ فيه الملف مباشرة، أو إرساله عبر ميزة المشاركة.",
            "الاستعادة تضيف المحفظة فقط دون حذف، وتقبل النسخ القديمة.",
            "نتيجة النسخ الاحتياطي والاستعادة (نجاح أو فشل) تظهر في بطاقة واضحة.",
        ),
        en = listOf(
            "New main-menu section: Back up & Restore.",
            "A backup holds the settings, custom themes, clipboard history, the learned word base and the wallet (cards and passkeys).",
            "Pressing Back up lets you protect the backup with a password or create it without one, with a warning that it may contain highly sensitive information.",
            "You can choose a folder in the phone storage or on the memory card and the file is saved there directly, or send it through the share sheet.",
            "Restore only adds the wallet and never deletes anything, and old backups are still accepted.",
            "The result of a backup or restore (success or failure) appears in a clear card.",
        ),
    ),
    UiChangelogEntry(
        version = "2dff2bc",
        ar = listOf(
            "اقتراحات الكلمات تعمل على الجوال فقط: قاموس عربي وإنجليزي كبير (نحو 150 ألف كلمة عربية و100 ألف إنجليزية)، وتظهر الكلمات التي تكمل ما كتبته، وفي العربية لا يهم التشكيل ولا شكل الألف والهمزة.",
            "توقّع الكلمة التالية بحسب آخر كلمتين، من قوائم جاهزة مبنية من ويكيبيديا ونصوص حوار، ومن كتابتك أنت.",
            "الكيبورد يتعلّم الكلمات التي تكتبها: الأحدث يتقدم على القديم، والكلمة التي تختارها من الاقتراحات تُحسب مرتين. يتوقف التعلّم في الوضع المخفي وحقول كلمات المرور، وزر «مسح ما تعلّمه الكيبورد» يمسحه.",
            "تصحيح الكلمات أثناء الكتابة: الكلمة غير المعروفة تظهر لها أقرب كلمة صحيحة في أول خانة، ثم الكلمة الأكثر استخدامًا لديك، ثم كلمة القاموس.",
            "حذف كلمة خاطئة: اضغط عليها 3 ثوانٍ في شريط الاقتراحات فتهتز وتُحذف ولا تُقترح مرة أخرى.",
            "زر في الصف السفلي بأيقونة A يشغّل الاقتراحات ويوقفها (أخضر عند التشغيل)، والفاصلة في الضغط المطول على زر النقطة.",
            "عند اختيار كلمة من الاقتراحات تُضاف مسافة بعدها وتظهر مباشرة اقتراحات الكلمة التالية، وتحسّنت الموثوقية خاصة في تطبيقات مثل جيميناي.",
            "إصلاح: لم تعد الاقتراحات تعمل بعد إيقاف زر الاقتراحات، وإعداد «حجم نص الاقتراحات» يغيّر حجم الكلمات في الشريط.",
        ),
        en = listOf(
            "Word suggestions work on the phone only: a big Arabic and English dictionary (about 150k Arabic and 100k English words), completing the word you are typing; in Arabic, diacritics and alef/hamza forms are ignored.",
            "Next-word prediction uses the last two words, from bundled lists built from Wikipedia and dialogue text, and from your own typing.",
            "The keyboard learns the words you type: recent ones rank above old ones, and a word picked from the suggestions counts twice. Learning is off in incognito mode and password fields, and the \"Clear what the keyboard learned\" button wipes it.",
            "Typo correction while typing: an unknown word gets the closest correct word in the first slot, then your most used word, then the dictionary word.",
            "Remove a wrong word: hold it in the suggestion bar for 3 seconds; it vibrates, is removed and is never suggested again.",
            "A key in the bottom row with an A icon turns suggestions on and off (green while on); the comma is on the period key's long press.",
            "Tapping a suggested word adds a space after it and shows the next-word suggestions right away; reliability is better, especially in apps such as Gemini.",
            "Fix: suggestions no longer keep working after the suggestions button is turned off, and the \"suggestion text size\" setting changes the size of the words in the bar.",
        ),
    ),
    UiChangelogEntry(
        version = "0b84c3b",
        ar = listOf(
            "تخصيص المفاتيح: المعاينة هي لوحة المفاتيح الفعلية بنفس المقاسات والثيم والخط، ثابتة في الأعلى، وتظهر المفاتيح المخفية والمدموجة باهتة وعليها خط.",
            "يمكنك دمج عدة حروف في مفتاح واحد، ونقل عناصر القائمة المنبثقة بين المفاتيح بالسحب إلى مستطيل منقط يعمل كطاولة، وحذفها بزر ✕.",
            "تظهر أيقونة ترس صغيرة على كل مفتاح تم تعديله.",
            "التعديلات تبقى في مسودة ولا تُحفظ إلا بزر الحفظ، وعند الرجوع مع تغييرات غير محفوظة يظهر سؤال: حفظ أو تجاهل أو إلغاء.",
            "خيار «حواف المفاتيح» في إعدادات لوحة المفاتيح للتحكم في انحناء حواف الأزرار.",
        ),
        en = listOf(
            "Key customization: the preview is the real keyboard (same sizes, theme and font), fixed at the top, and removed or merged keys are shown dimmed with a line through them.",
            "You can merge several letters into one key, move long-press items between keys by dragging them into a dashed tray, and delete them with ✕.",
            "A small gear appears on every key you changed.",
            "Changes stay in a draft until the Save button is pressed, and going back with unsaved changes asks: Save, Discard or Cancel.",
            "\"Key corners\" in Keyboard settings controls the roundness of the keys.",
        ),
    ),
    UiChangelogEntry(
        version = "7c862ba",
        ar = listOf(
            "تم إضافة ميزة حفظ بطاقات ومفاتيح المرور لتسهيل الشراء أونلاين أو تسجيل الدخول بسرعة.",
            "يمكنك الوصول الي الاختصار في قائمة زر الشعار او بالضغط المطول علي زر النقطه",
            "يمكنك إضافة بيانات بطاقاتك الائتمانية، وإضافة اسم المستخدم وكلمة المرور الخاصة بموقع ما، وإضافة صورة خاصة لكل بطاقة ليسهل تمييزها.",
            "تاريخ انتهاء البطاقة حقلان (شهر وسنة)، ورقم البطاقة والشهر والسنة تقبل الأرقام فقط.",
            "تعبئة البطاقة تلقائيًا: بعد كتابة رقم البطاقة يكمل الكيبورد تاريخ الانتهاء والاسم في الحقول التالية، ويتوقف عند رمز CVV.",
            "حفظ بيانات الدخول: بعد كتابة اسم المستخدم وكلمة المرور يسألك الكيبورد إن كنت تريد حفظهما، ثم تؤكد بالبصمة، وإن كان الحساب محفوظًا بكلمة مرور مختلفة يسألك إن كنت تريد تحديثها. يمكنك إيقاف الميزة من إعدادات المحفظة، ولا تعمل في وضع التخفي.",
            "ملاحظة المطور: طبعاً يا عزيزي البيانات كلها بتتحفظ وتتشفر محلياً على جهازك والتطبيق ملوش أي وصول لشبكة الإنترنت، ولكن للأمان إياك إنك تحفظ رمز CVV هنا، احفظها في دماغك بس، دماغك مش بتتهكر (إلا من مراتك طبعاً).",
        ),
        en = listOf(
            "Added saving of cards and passkeys to make buying online or signing in quick.",
            "You can reach the shortcut from the logo button menu or by long-pressing the period key.",
            "You can add your credit card details, the username and password of a website, and a picture to each card so it is easy to tell apart.",
            "The card expiry date is two fields (month and year), and the card number, month and year accept digits only.",
            "Card auto-fill: after typing the card number the keyboard fills the expiry date and the name in the next fields and stops at the CVV.",
            "Saving logins: after you type a user name and a password the keyboard asks whether to save them, then you confirm with the fingerprint; if the account is saved with a different password it asks whether to update it. You can switch the feature off in the wallet settings, and it never works in incognito mode.",
            "Developer's note: of course, all the data is saved and encrypted locally on your device and the app has no access to the internet. But for safety, never save the CVV code here; keep it in your head only. Your head cannot be hacked (except by your wife, of course).",
        ),
    ),
    UiChangelogEntry(
        version = "a6d0eb7",
        ar = listOf(
            "لوحة تعديل النص: تتحكم في مؤشر الكتابة ليتحرك في أي اتجاه، وتختار النص الذي تريد تحديده، مع نسخ وقص ولصق وبحث. المفاتيح التي لا يمكنها العمل تظهر باهتة.",
            "لوحة الأرقام: ترتيب الأرقام 1 2 3 / 4 5 6 / 7 8 9 من اليسار إلى اليمين.",
            "«النص المنسوخ حديثًا»: حبة في الشريط تلصق النص بضغطة، والضغط المطول عليها يخفيها، وتظهر أيقونة الهاتف عند نسخ رقم هاتف، ومدة الإخفاء قابلة للتغيير من إعدادات الحافظة.",
        ),
        en = listOf(
            "Edit-text panel: move the cursor in any direction and select the text you want, with copy, cut, paste and search. Keys which cannot act are dimmed.",
            "Numeric pad: the digits are 1 2 3 / 4 5 6 / 7 8 9 from left to right.",
            "\"Recently copied text\": a chip in the toolbar pastes the text with one tap, holding it dismisses it, a phone icon shows when a phone number is copied, and the hold time can be changed in the clipboard settings.",
        ),
    ),
    UiChangelogEntry(
        version = "21d8a52",
        ar = listOf(
            "زر الشعار يفتح لوحة بكل إجراءات الشريط، ويمكنك ترتيبها بالضغط المطول والسحب، وتتبع ترتيب الإعدادات.",
            "أزرار الشريط قابلة للتخصيص (ضغطة وضغطة مطولة بقائمة)، ويمكنك اختيار الأزرار الظاهرة وترتيبها وحجم أيقوناتها من إعدادات الشريط الذكي.",
            "قائمة اللغة (بالضغط المطول على صندوق اللغة): لغات وأرقام ورموز وثيمات وإعدادات، بأيقونات وحركة سلسة.",
            "أيقونات جديدة للأزرار وللشعار (الدرع) وللإعدادات.",
            "عند تغيير اللغة وأنت في لوحة الأرقام أو الرموز تبقى في نفس اللوحة.",
        ),
        en = listOf(
            "The logo button opens a panel with all toolbar actions; you can reorder them by long-pressing and dragging, and it follows the order in Settings.",
            "Customizable toolbar slots (tap and long-press menu); you can choose which buttons show, their order and the icon size in the smartbar settings.",
            "The language menu (long-press the language box): languages, numbers, symbols, themes and settings, with icons and smooth animation.",
            "New icons for the buttons, the logo (the shield) and settings.",
            "Switching language while on the numeric or symbols panel keeps you on that panel.",
        ),
    ),
    UiChangelogEntry(
        version = "a2ffc90",
        ar = listOf(
            "خيار «حجم الإيموجي» بخمسة مستويات، ولوحة الإيموجي بقائمة عمودية واحدة لكل الفئات.",
            "«حجم تلميحات الرموز»: شريطان للتحكم في حجم التلميحات الصغيرة أعلى الأزرار وفي تلاشيها. الأرقام إنجليزية والرقم العربي في قائمة الضغط المطوّل.",
            "«حواف النوافذ المنبثقة»: يتحكم في انحناء النافذة التي تظهر عند الضغط على الحرف أو الضغط المطوّل، ولها خطوط فاصلة رفيعة وصارت أكبر بنسبة 15%.",
            "زر الإدخال أخضر افتراضيًا بنفس درجة مفتاح الاقتراحات (إذا لم تختر ثيمًا).",
            "خيار «الخط المستخدم» في المظهر: اختيار ملف خط (ttf/otf) مع معاينة وتكبير وتصغير وإعادة ضبط.",
            "خيار «تكرار المسافة» في الضغط المطول على المسافة.",
        ),
        en = listOf(
            "Emoji size option with five levels, and the emoji panel is one vertical list for all categories.",
            "\"Symbol hint size\": two sliders for the size and the fade of the small hints on top of the keys. The digits are western and the Arabic digit shows in the long-press popup.",
            "\"Popup corners\" controls the roundness of the popup shown when you press or long-press a key; it has thin divider lines and is 15% bigger.",
            "The enter key is green by default, the same shade as the suggestions key (when no theme is chosen).",
            "\"Keyboard font\" in Appearance: pick a ttf/otf font with preview, size control and reset.",
            "\"Repeat space\" option for long-pressing the space bar.",
        ),
    ),
    UiChangelogEntry(
        version = "f12f127",
        ar = listOf(
            "الإدخال الصوتي المدمج: يظهر شريط استماع بحبة خضراء نابضة، والضغط عليها يوقف الاستماع مؤقتاً ويكمله، والسهم يخرج من الوضع. يُفعَّل من الإعدادات > لوحة المفاتيح، ويطلب إذن الميكروفون مرة واحدة.",
            "«إدخال صوتي» زر عادي في الشريط: يظهر في قائمة الشعار ويمكن تغيير ترتيبه أو إخفاؤه.",
        ),
        en = listOf(
            "Built-in voice typing: a listening bar with a pulsing green pill; tap it to pause or continue, and the arrow leaves the mode. Turn it on in Settings > Keyboard; it asks for the microphone permission once.",
            "\"Voice input\" is a normal toolbar button: it shows in the logo menu and can be moved or hidden.",
        ),
    ),
    UiChangelogEntry(
        version = "3044045",
        ar = listOf(
            "قسم «الثيمات الجاهزة» في المظهر: اختيار صورة كخلفية للوحة، وثيمات جاهزة نهارية وليلية تظهر كبطاقات معاينة بألوانها (علامة ✓ على المستخدم)، وزر «إلغاء تطبيق الثيمات» للرجوع للافتراضي.",
            "عند استخدام صورة كخلفية تصير خلفية المفاتيح ضبابية (زجاج مصنفر) تُظهر الجزء الذي خلف كل زر، وكذلك النوافذ المنبثقة وقوائم الشريط العلوي.",
            "ظل متدرج تحت شريط الأدوات عند اختيار صورة كخلفية.",
        ),
        en = listOf(
            "\"Ready themes\" section in Appearance: pick an image as the keyboard background, and ready-made day and night themes shown as preview cards in their own colors (✓ on the active one), plus a button to cancel the theme and return to default.",
            "With a background picture, key backgrounds are blurred (frosted glass) showing the part behind each key, and so are the popups and the toolbar menus.",
            "A soft gradient shadow under the toolbar when a background picture is used.",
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
        version = "e5bef3d",
        ar = listOf(
            "الاسم الجديد «UI Keyboard» وأيقونة التطبيق وشاشة الافتتاح وقسم «حول المطور».",
            "«سجل التغييرات» في «حول التطبيق» يفتح نافذة داخل التطبيق بقائمة التعديلات.",
            "قوائم الكلمات مصدرها مشروع FrequencyWords (ترخيص CC BY-SA 4.0) والمصدر مذكور في «حول».",
            "نقطة البداية: نسخة FlorisBoard v0.5.2 المستقرة مع تخصيص الشريط والأزرار.",
        ),
        en = listOf(
            "The new name \"UI Keyboard\", the app icon, the opening screen and the «About the developer» section.",
            "«Changelog» in About opens an in-app dialog listing the changes.",
            "The word lists come from the FrequencyWords project (CC BY-SA 4.0); the source is credited in About.",
            "Starting point: stable FlorisBoard v0.5.2 with toolbar and key customization.",
        ),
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
