package com.ndhrw.utils

import android.content.Context
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.*

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
fun Fragment.toast(msg: String) = requireContext().toast(msg)

fun Long.toDateString(format: String = "dd MMM yyyy"): String =
    SimpleDateFormat(format, Locale.getDefault()).format(Date(this))

fun Long.toDateTimeString(): String = toDateString("dd MMM yyyy, hh:mm a")

fun String.isValidPhone(): Boolean = matches(Regex("^[6-9]\\d{9}$"))
fun String.isValidEmail(): Boolean = Patterns.EMAIL_ADDRESS.matcher(this).matches()
fun String.isValidHealthId(): Boolean = matches(Regex("^\\d{14}$"))

fun generateHealthId(): String {
    val ts = System.currentTimeMillis().toString().takeLast(10)
    val rand = (1000..9999).random()
    return "${ts}${rand}"
}

fun generateUUID(): String = UUID.randomUUID().toString()
