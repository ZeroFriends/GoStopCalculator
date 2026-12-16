package zero.friends.gostopcalculator.util

import java.text.NumberFormat
import java.util.Locale

actual fun Int.separateComma(): String = NumberFormat.getInstance(Locale.US).format(this)
actual fun Long.separateComma(): String = NumberFormat.getInstance(Locale.US).format(this)
