package com.hazri.app.ui

import com.hazri.app.backup.RestoreResult
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

fun fmtNum(v: Int): String = String.format(Locale.US, "%,d", v)

/** English words. [UrStr] overrides every one of them in Urdu. */
open class Str {
    open val isUrdu = false
    open val lang = "en"
    open val app = "Hazri"

    open val navAtt = "Attendance"
    open val navMoney = "Money"
    open val navMonth = "Month"
    open val navStaff = "Employees"
    open val navSet = "Settings"

    open val today = "Today"
    open val backToToday = "Back to today"
    open val present = "Present"
    open val absent = "Absent"
    open val notMarked = "Not marked"
    open val allPresent = "All present"
    open val save = "Save"
    open val given = "Given on this day"
    open val noneGiven = "Nothing given on this day yet."
    open val pickFirst = "Tap an employee first"
    open val otherAmount = "Other amount"
    open val saveAsButton = "Save as a button"
    open val clearAmount = "Clear amount"
    open val rupees = "Rs"
    open val monthTotal = "Pocket money this month"

    open val staff = "Employees"
    open val trash = "Trash"
    open val addEmployee = "Add employee"
    open val editEmployee = "Edit employee"
    open val name = "Name"
    open val enterName = "Enter a name"
    open val camera = "Camera"
    open val gallery = "Gallery"
    open val otherFace = "Other face"
    open val removePhoto = "No photo"
    open val photoFailed = "Couldn't use that photo"
    open val noEmployees = "No employees yet. Add your first employee."
    open val trashHelp = "Deleted employees stay here with their records. Bring them back or delete them forever."
    open val trashEmpty = "Trash is empty. Deleted employees will show up here."
    open val restore = "Restore"
    open val deleteForever = "Delete forever"
    open val deleteForever2 = "Tap the red button again to delete forever, with all their records."
    open val deletedOn = "Deleted"
    open val movedToTrash = "moved to trash"
    open val restored = "restored"
    open val deletedForever = "deleted forever"
    open val removed = "removed"
    open val undo = "Undo"
    open val saved = "Saved"
    open val delete = "Delete"
    open val edit = "Edit"
    open val close = "Close"

    open val settings = "Settings"
    open val language = "Language"
    open val look = "Light or dark"
    open val light = "Light"
    open val dark = "Dark"
    open val sound = "Voice and sounds"
    open val on = "On"
    open val off = "Off"
    open val pastDays = "Changes to past days"
    open val pastHelp = "When locked, only today's attendance and pocket money can be changed. Past days can still be viewed."
    open val locked = "Locked"
    open val allowed = "Allowed"
    open val lockMsg = "Past day: view only"
    open val lockHelp = "Past days are locked. You can allow changes in Settings."
    open val extraButtons = "Extra money buttons"
    open val addButton = "Add button"

    open val drive = "Google Drive backup"
    open val driveIntro = "Connect once. Hazri then saves everything to a \"Hazri backups\" folder in your Google Drive every day and a few minutes after every change."
    open val connectDrive = "Connect Google Drive"
    open val backupNow = "Back up now"
    open val restoreBackup = "Restore"
    open val restoreConfirm = "Tap Restore again to replace everything on this phone with the newest backup."
    open val disconnect = "Disconnect"
    open val working = "Working…"
    open val noBackupYet = "No backup yet."
    open val backedUp = "Backed up to Google Drive"
    open val nothingToBackUp = "Add an employee first"
    open val notBackedUp = "Not backed up. Will try again when online."
    open val connectAgain = "Connect again"
    open val disconnected = "Disconnected. Drive backups stopped."
    open val noBackups = "No Hazri backups in this Drive yet"
    open val phoneBackup = "Android also keeps a copy in the phone's Google account automatically."

    open fun err(code: String): String = when {
        code == "cancelled" -> "Sign-in cancelled"
        code == "offline" -> "No internet connection"
        code == "setup" -> "Google sign-in isn't set up for Hazri yet (code 10). Finish the Google Cloud step."
        code == "signin" -> "Connect Google Drive again to keep backing up"
        else -> "Something went wrong (" + code.removePrefix("other:") + ")"
    }

    open fun connectedAs(email: String) = "Connected: $email"
    open fun lastBackup(at: String) = "Last backup $at. Backs up every day and after changes."
    open fun restoreResult(r: RestoreResult): String = when (r) {
        is RestoreResult.Done -> "Restored the backup of ${whenMs(r.createdMs)} (${r.employees} employees)"
        RestoreResult.NoBackups -> noBackups
        RestoreResult.NotConnected -> connectDrive
        is RestoreResult.Failed -> err(r.code)
    }

    open val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    open val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    open fun date(d: LocalDate) = "${weekdays[d.dayOfWeek.value - 1]}, ${d.dayOfMonth} ${months[d.monthValue - 1].take(3)}"
    open fun monthYear(m: YearMonth) = "${months[m.monthValue - 1]} ${m.year}"
    open fun time(minute: Int): String {
        val h = minute / 60
        val h12 = if (h % 12 == 0) 12 else h % 12
        return String.format(Locale.US, "%d:%02d %s", h12, minute % 60, if (h < 12) "am" else "pm")
    }

    open fun whenMs(ms: Long): String {
        val t = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
        val day = t.toLocalDate()
        val clock = time(t.hour * 60 + t.minute)
        return if (day == LocalDate.now()) "${today.lowercase()}, $clock" else "${date(day)}, $clock"
    }

    open fun amountPlain(v: Int) = "Rs " + fmtNum(v)
    open fun spokenMark(name: String, isPresent: Boolean) = name + ", " + (if (isPresent) present else absent)
    open fun spokenPay(name: String, amount: Int) = "$amount rupees to $name"
}

object EnStr : Str()

object UrStr : Str() {
    override val isUrdu = true
    override val lang = "ur"
    override val app = "حاضری"

    override val navAtt = "حاضری"
    override val navMoney = "جیب خرچ"
    override val navMonth = "حساب"
    override val navStaff = "ملازمین"
    override val navSet = "ترتیبات"

    override val today = "آج"
    override val backToToday = "آج پر جائیں"
    override val present = "حاضر"
    override val absent = "غیر حاضر"
    override val notMarked = "باقی"
    override val allPresent = "سب حاضر"
    override val save = "محفوظ کریں"
    override val given = "اس دن دیے گئے"
    override val noneGiven = "اس دن ابھی کچھ نہیں دیا گیا۔"
    override val pickFirst = "پہلے ملازم چنیں"
    override val otherAmount = "اپنی رقم"
    override val saveAsButton = "بٹن بنائیں"
    override val clearAmount = "رقم صاف کریں"
    override val rupees = "روپے"
    override val monthTotal = "اس مہینے کا جیب خرچ"

    override val staff = "ملازمین"
    override val trash = "کوڑے دان"
    override val addEmployee = "نیا ملازم"
    override val editEmployee = "ملازم بدلیں"
    override val name = "نام"
    override val enterName = "نام لکھیں"
    override val camera = "کیمرہ"
    override val gallery = "گیلری"
    override val otherFace = "اور چہرہ"
    override val removePhoto = "تصویر ہٹائیں"
    override val photoFailed = "یہ تصویر نہیں لگ سکی"
    override val noEmployees = "ابھی کوئی ملازم نہیں۔ پہلا ملازم شامل کریں۔"
    override val trashHelp = "مٹائے گئے ملازم اپنے ریکارڈ سمیت یہاں رہتے ہیں۔ انہیں واپس لائیں یا ہمیشہ کے لیے مٹا دیں۔"
    override val trashEmpty = "کوڑے دان خالی ہے۔ مٹائے گئے ملازم یہاں نظر آئیں گے۔"
    override val restore = "واپس لائیں"
    override val deleteForever = "ہمیشہ کے لیے مٹائیں"
    override val deleteForever2 = "ہمیشہ کے لیے مٹانے کو لال بٹن دوبارہ دبائیں۔ سارا ریکارڈ بھی مٹ جائے گا۔"
    override val deletedOn = "مٹایا گیا"
    override val movedToTrash = "کوڑے دان میں چلا گیا"
    override val restored = "واپس آ گیا"
    override val deletedForever = "ہمیشہ کے لیے مٹ گیا"
    override val removed = "ہٹا دیا"
    override val undo = "واپس"
    override val saved = "محفوظ ہو گیا"
    override val delete = "مٹائیں"
    override val edit = "بدلیں"
    override val close = "بند کریں"

    override val settings = "ترتیبات"
    override val language = "زبان"
    override val look = "روشن یا اندھیرا"
    override val light = "روشن"
    override val dark = "اندھیرا"
    override val sound = "آواز"
    override val on = "چالو"
    override val off = "بند"
    override val pastDays = "پچھلے دنوں میں تبدیلی"
    override val pastHelp = "بند ہو تو صرف آج کی حاضری اور جیب خرچ بدل سکتے ہیں۔ پچھلے دن دیکھے جا سکتے ہیں۔"
    override val locked = "بند"
    override val allowed = "اجازت ہے"
    override val lockMsg = "پچھلا دن: صرف دیکھ سکتے ہیں"
    override val lockHelp = "پچھلے دن بند ہیں۔ ترتیبات میں اجازت دے سکتے ہیں۔"
    override val extraButtons = "پیسوں کے اضافی بٹن"
    override val addButton = "نیا بٹن"

    override val drive = "گوگل ڈرائیو بیک اپ"
    override val driveIntro = "ایک بار جوڑیں۔ پھر حاضری سارا ریکارڈ آپ کی گوگل ڈرائیو کے \"Hazri backups\" فولڈر میں ہر روز اور ہر تبدیلی کے چند منٹ بعد محفوظ کرے گی۔"
    override val connectDrive = "گوگل ڈرائیو جوڑیں"
    override val backupNow = "ابھی بیک اپ"
    override val restoreBackup = "واپس لائیں"
    override val restoreConfirm = "دوبارہ دبائیں: اس فون کا سارا ریکارڈ تازہ ترین بیک اپ سے بدل جائے گا۔"
    override val disconnect = "ڈرائیو ہٹائیں"
    override val working = "کام ہو رہا ہے…"
    override val noBackupYet = "ابھی کوئی بیک اپ نہیں۔"
    override val backedUp = "گوگل ڈرائیو پر بیک اپ ہو گیا"
    override val nothingToBackUp = "پہلے ملازم شامل کریں"
    override val notBackedUp = "بیک اپ نہیں ہوا۔ انٹرنیٹ آنے پر دوبارہ کوشش ہو گی۔"
    override val connectAgain = "دوبارہ جوڑیں"
    override val disconnected = "ڈرائیو ہٹا دی۔ بیک اپ بند ہو گئے۔"
    override val noBackups = "اس ڈرائیو میں ابھی حاضری کا کوئی بیک اپ نہیں"
    override val phoneBackup = "اینڈرائیڈ فون کے گوگل اکاؤنٹ میں بھی خود بخود ایک کاپی رکھتا ہے۔"

    override fun err(code: String): String = when {
        code == "cancelled" -> "جوڑنا روک دیا گیا"
        code == "offline" -> "انٹرنیٹ نہیں ہے"
        code == "setup" -> "حاضری کے لیے گوگل ابھی سیٹ نہیں (کوڈ 10)۔ گوگل کلاؤڈ والا قدم مکمل کریں۔"
        code == "signin" -> "بیک اپ جاری رکھنے کے لیے ڈرائیو دوبارہ جوڑیں"
        else -> "کچھ غلط ہو گیا (" + code.removePrefix("other:") + ")"
    }

    override fun connectedAs(email: String) = "جڑی ہوئی: $email"
    override fun lastBackup(at: String) = "آخری بیک اپ: $at۔ ہر روز اور ہر تبدیلی کے بعد بیک اپ ہوتا ہے۔"
    override fun restoreResult(r: RestoreResult): String = when (r) {
        is RestoreResult.Done -> "${whenMs(r.createdMs)} کا بیک اپ واپس آ گیا (${r.employees} ملازم)"
        RestoreResult.NoBackups -> noBackups
        RestoreResult.NotConnected -> connectDrive
        is RestoreResult.Failed -> err(r.code)
    }

    override val weekdays = listOf("پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ", "اتوار")
    override val months = listOf(
        "جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون",
        "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر",
    )

    override fun date(d: LocalDate) = "${weekdays[d.dayOfWeek.value - 1]}، ${d.dayOfMonth} ${months[d.monthValue - 1]}"
    override fun monthYear(m: YearMonth) = "${months[m.monthValue - 1]} ${m.year}"
    override fun time(minute: Int): String {
        val h = minute / 60
        val h12 = if (h % 12 == 0) 12 else h % 12
        return String.format(Locale.US, "%d:%02d", h12, minute % 60)
    }

    override fun whenMs(ms: Long): String {
        val t = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
        val day = t.toLocalDate()
        val clock = time(t.hour * 60 + t.minute)
        return if (day == LocalDate.now()) "$today، $clock" else "${date(day)}، $clock"
    }

    override fun amountPlain(v: Int) = fmtNum(v) + " روپے"
    override fun spokenMark(name: String, isPresent: Boolean) = name + "، " + (if (isPresent) present else absent)
    override fun spokenPay(name: String, amount: Int) = "$name کو $amount روپے دیے"
}
