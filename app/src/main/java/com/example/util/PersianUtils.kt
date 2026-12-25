package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun toEnDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '۰'..'۹' -> sb.append((ch - '۰').toString())
            in '٠'..'٩' -> sb.append((ch - '٠').toString())
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun toFaDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        if (ch in '0'..'9') sb.append(PERSIAN_DIGITS[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
}

fun toFaNum(value: Long): String {
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = '٬'
    }
    val formatted = DecimalFormat("#,###", symbols).format(value)
    return toFaDigits(formatted)
}

fun toFaNum(value: Double, decimals: Int = 0): String {
    return if (decimals <= 0) {
        toFaNum(kotlin.math.round(value).toLong())
    } else {
        val pattern = "#,##0." + "#".repeat(decimals)
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = '٬'
            decimalSeparator = '٫'
        }
        toFaDigits(DecimalFormat(pattern, symbols).format(value))
    }
}

fun toFaNum(value: Int): String = toFaNum(value.toLong())

fun formatClockNow(): String {
    val cal = Calendar.getInstance()
    val h = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
    val s = cal.get(Calendar.SECOND).toString().padStart(2, '0')
    return toFaDigits("$h:$m:$s")
}

fun formatShortClockNow(): String {
    val cal = Calendar.getInstance()
    val h = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
    return toFaDigits("$h:$m")
}

/**
 * Pure Kotlin Gregorian -> Jalali (Solar Hijri) converter (works on API 24+).
 */
data class JalaliDate(val year: Int, val month: Int, val day: Int, val dayOfWeekFa: String) {
    fun formattedShort(): String =
        toFaDigits("$year/${month.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}")

    fun formattedLong(): String {
        val months = arrayOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        val mName = months.getOrElse(month - 1) { "دی" }
        return "$dayOfWeekFa، ${toFaDigits(day.toString())} $mName ${toFaDigits(year.toString())}"
    }
}

fun currentJalaliDate(): JalaliDate {
    val cal = Calendar.getInstance()
    val gy = cal.get(Calendar.YEAR)
    val gm = cal.get(Calendar.MONTH) + 1
    val gd = cal.get(Calendar.DAY_OF_MONTH)
    val dowFa = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SATURDAY -> "شنبه"
        Calendar.SUNDAY -> "یکشنبه"
        Calendar.MONDAY -> "دوشنبه"
        Calendar.TUESDAY -> "سه‌شنبه"
        Calendar.WEDNESDAY -> "چهارشنبه"
        Calendar.THURSDAY -> "پنج‌شنبه"
        else -> "جمعه"
    }
    return gregorianToJalali(gy, gm, gd, dowFa)
}

fun gregorianToJalali(gy: Int, gm: Int, gd: Int, dowFa: String = ""): JalaliDate {
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
    var jy = -1595 + 33 * (days / 12053)
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + days / 31
        jd = 1 + days % 31
    } else {
        jm = 7 + (days - 186) / 30
        jd = 1 + (days - 186) % 30
    }
    return JalaliDate(jy, jm, jd, dowFa)
}

/**
 * Converts a numeric Toman amount to natural Persian words for official invoices.
 */
fun numberToPersianWords(num: Long): String {
    val n = abs(num)
    if (n == 0L) return "صفر"
    val ones = arrayOf("", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه")
    val teens = arrayOf("ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده")
    val tens = arrayOf("", "", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود")
    val hundreds = arrayOf("", "صد", "دویست", "سیصد", "چهارصد", "پانصد", "ششصد", "هفتصد", "هشتصد", "نهصد")
    val scales = arrayOf("", "هزار", "میلیون", "میلیارد", "تریلیون")

    fun chunkToWords(c: Int): String {
        val parts = mutableListOf<String>()
        val h = c / 100
        val rem = c % 100
        if (h > 0) parts += hundreds[h]
        if (rem in 10..19) {
            parts += teens[rem - 10]
        } else {
            val t = rem / 10
            val o = rem % 10
            if (t > 0) parts += tens[t]
            if (o > 0) parts += ones[o]
        }
        return parts.joinToString(" و ")
    }

    val chunks = mutableListOf<Int>()
    var temp = n
    while (temp > 0) {
        chunks += (temp % 1000).toInt()
        temp /= 1000
    }
    return chunks.mapIndexedNotNull { idx, c ->
        if (c == 0) null
        else {
            val scale = scales.getOrElse(idx) { "" }
            if (scale.isNotEmpty()) "${chunkToWords(c)} $scale" else chunkToWords(c)
        }
    }.reversed().joinToString(" و ")
}

/**
 * Result from offline Iranian bank SMS parsing.
 */
data class ParsedSmsResult(
    val bankName: String,
    val amountToman: Long,
    val isIncome: Boolean,
)

fun parseBankSms(raw: String): ParsedSmsResult? {
    val text = toEnDigits(raw)
    val numRegex = Regex("""\d[\d,٬]{2,}""")
    val numbers = numRegex.findAll(text)
        .mapNotNull { it.value.replace(",", "").replace("٬", "").toLongOrNull() }
        .filter { it >= 1000L }
        .toList()
    if (numbers.isEmpty()) return null

    val isDeposit = Regex("واریز|افزایش|بستانکار|\\+").containsMatchIn(text)
    val isWithdraw = Regex("برداشت|خرید|انتقال|کسر|بدهکار|-").containsMatchIn(text)
    val isRial = Regex("ریال|IRR", RegexOption.IGNORE_CASE).containsMatchIn(text)
    val amount = if (isRial) (numbers.first() / 10L) else numbers.first()
    val bankMatch = Regex("بلوبانک|بلو|ملت|ملی|سامان|پاسارگاد|تجارت|صادرات|سپه|آینده|شهر|رسالت|مهر").find(text)
    val bankName = bankMatch?.value ?: "بانکی"
    val isIncome = isDeposit && !isWithdraw
    return ParsedSmsResult(bankName = bankName, amountToman = amount, isIncome = isIncome)
}

fun playChimeBeep() {
    try {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
        tone.startTone(ToneGenerator.TONE_PROP_ACK, 260)
    } catch (_: Throwable) {
    }
}

fun triggerHapticTap(context: Context, enabled: Boolean) {
    if (!enabled) return
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(18L)
            }
        }
    } catch (_: Throwable) {
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun openMessenger(context: Context, platformId: String, targetRaw: String, message: String): Boolean {
    val cleanTarget = targetRaw.trim().removePrefix("@")
    return try {
        val uri = when (platformId) {
            "whatsapp" -> {
                val phone = toEnDigits(cleanTarget).replace(Regex("[^0-9]"), "")
                    .let { if (it.startsWith("0")) "98${it.drop(1)}" else it }
                Uri.parse("https://wa.me/$phone?text=${Uri.encode(message)}")
            }
            "telegram" -> {
                copyToClipboard(context, "hamrah_msg", message)
                Uri.parse("https://t.me/$cleanTarget")
            }
            "rubika" -> {
                copyToClipboard(context, "hamrah_msg", message)
                Uri.parse("https://rubika.ir/$cleanTarget")
            }
            "eitaa" -> {
                copyToClipboard(context, "hamrah_msg", message)
                Uri.parse("https://eitaa.com/$cleanTarget")
            }
            "bale" -> {
                copyToClipboard(context, "hamrah_msg", message)
                Uri.parse("https://ble.ir/$cleanTarget")
            }
            "email" -> {
                Uri.parse("mailto:${Uri.encode(cleanTarget)}?subject=${Uri.encode("پیام از همراه هوشمند")}&body=${Uri.encode(message)}")
            }
            else -> Uri.parse("https://t.me/$cleanTarget")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Throwable) {
        copyToClipboard(context, "hamrah_msg", message)
        false
    }
}

fun maskMoney(amount: Long, privacyMode: Boolean, suffix: String = " تومان"): String =
    if (privacyMode) "••••••" else "${toFaNum(amount)}$suffix"

fun maskMoney(amount: Double, privacyMode: Boolean, suffix: String = " تومان"): String =
    maskMoney(floor(amount).toLong(), privacyMode, suffix)
