package com.example.wifimaccontroller

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var current: TextView
    private lateinit var status: TextView
    private lateinit var macInput: EditText
    private val iface = "wlan0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(15, 23, 42)
        window.navigationBarColor = Color.rgb(15, 23, 42)

        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(248, 250, 252))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(text("WiFi MAC Controller", 26, Color.rgb(15,23,42), true))
        content.addView(text("إدارة عنوان MAC عبر صلاحيات Magisk Root", 14, Color.DKGRAY, false))
        content.addView(gap(22))
        content.addView(text("واجهة الشبكة", 14, Color.GRAY, true))
        content.addView(text("wlan0  •  Qualcomm Wi-Fi", 18, Color.rgb(15,23,42), true))
        content.addView(gap(18))
        content.addView(text("عنوان MAC الحالي", 14, Color.GRAY, true))
        current = text("اضغط تحديث لقراءة العنوان", 20, Color.rgb(2,132,199), true)
        content.addView(current)
        val refresh = button("تحديث العنوان") { refreshMac() }
        content.addView(refresh)
        content.addView(gap(18))
        content.addView(text("أدخل عنوان MAC المطلوب", 14, Color.GRAY, true))
        macInput = EditText(this).apply {
            hint = "02:11:22:33:44:55"
            setSingleLine(true)
            textSize = 18f
            setText("02:11:22:33:44:55")
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.WHITE)
        }
        content.addView(macInput)
        content.addView(gap(12))
        content.addView(button("تغيير MAC الآن") { applyMac() })
        content.addView(gap(10))
        content.addView(button("توليد عنوان عشوائي") { macInput.setText(randomMac()) })
        content.addView(gap(20))
        status = text("الحالة: لم يتم الفحص بعد", 14, Color.DKGRAY, false)
        content.addView(status)
        content.addView(gap(12))
        content.addView(text("ملاحظات مهمة", 16, Color.rgb(15,23,42), true))
        content.addView(text(
            "• يتطلب التطبيق Magisk Root ومنح صلاحية SU.\n" +
            "• تغيير العنوان يفصل Wi-Fi مؤقتاً.\n" +
            "• قد يعيد نظام MIUI أو تعريف Qualcomm عنوان MAC عند الاتصال؛ لا يمكن ضمان ثباته على كل إصدار.\n" +
            "• استخدم عنواناً أحادياً محلي الإدارة يبدأ غالباً بـ 02. لا تستخدم عنوان جهاز آخر.",
            14, Color.DKGRAY, false
        ))
        setContentView(outer)
        refreshMac()
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 4, 0, 4)
        }

    private fun gap(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, h) }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false
        setOnClickListener { action() }
    }

    private fun randomMac(): String {
        val b = ByteArray(6)
        java.security.SecureRandom().nextBytes(b)
        b[0] = ((b[0].toInt() and 0xFC) or 0x02).toByte()
        return b.joinToString(":") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun validMac(mac: String): Boolean {
        if (!mac.matches(Regex("(?i)^([0-9a-f]{2}:){5}[0-9a-f]{2}$"))) return false
        val first = mac.substring(0, 2).toInt(16)
        return (first and 1) == 0 && mac != "00:00:00:00:00:00"
    }

    private fun root(command: String): String {
        val p = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
        val out = p.inputStream.bufferedReader().readText()
        val err = p.errorStream.bufferedReader().readText()
        val code = p.waitFor()
        return "exit=$code\n$out\n$err".trim()
    }

    private fun refreshMac() {
        Thread {
            val result = root("ip link show dev $iface; echo SYSFS=$(cat /sys/class/net/$iface/address 2>/dev/null)")
            runOnUiThread {
                val match = Regex("link/ether ([0-9a-fA-F:]{17})").find(result)?.groupValues?.get(1)
                current.text = match ?: "تعذر قراءة العنوان"
                status.text = if (result.contains("exit=0")) "تمت قراءة الواجهة.\n$result" else "فشل الفحص أو لم تُمنح صلاحية الروت.\n$result"
            }
        }.start()
    }

    private fun applyMac() {
        val mac = macInput.text.toString().trim().lowercase(Locale.US)
        if (!validMac(mac)) {
            status.text = "عنوان غير صالح. استخدم ست مجموعات hex مفصولة بنقطتين، وعنوان unicast."
            return
        }
        status.text = "جارٍ طلب صلاحية الروت وتطبيق العنوان..."
        Thread {
            val command = "ip link set dev $iface down && ip link set dev $iface address $mac && ip link set dev $iface up; sleep 2; ip link show dev $iface; echo SYSFS=\$(cat /sys/class/net/$iface/address 2>/dev/null)"
            val result = root(command)
            val found = Regex("link/ether ([0-9a-fA-F:]{17})").find(result)?.groupValues?.get(1)?.lowercase(Locale.US)
            runOnUiThread {
                current.text = found ?: "غير متاح"
                status.text = if (found == mac) {
                    "نجح الأمر: الواجهة تعرض العنوان المطلوب حالياً. افحص الراوتر للتأكد من العنوان المستخدم بعد الاتصال.\n$result"
                } else {
                    "لم يثبت العنوان المطلوب؛ قد يكون النظام أو تعريف Qualcomm أعاد تغييره.\n$result"
                }
            }
        }.start()
    }
}
