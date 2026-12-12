package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri

object ContactLauncher {

    fun openWhatsApp(
        context: Context,
        rawPhone: String,
        onMessage: (String) -> Unit
    ) {
        val waUrl = BengaliFormatters.formatWhatsAppUrl(rawPhone)
        if (waUrl == null) {
            onMessage("বৈধ WhatsApp / মোবাইল নম্বর পাওয়া যায়নি")
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            onMessage("WhatsApp বা ব্রাউজার খোলা যায়নি")
        }
    }

    fun openImo(
        context: Context,
        rawPhone: String,
        onMessage: (String) -> Unit
    ) {
        val normalized = BengaliFormatters.normalizePhoneForChat(rawPhone)
        if (normalized == null) {
            onMessage("বৈধ Imo / মোবাইল নম্বর পাওয়া যায়নি")
            return
        }
        val internationalPhone = "+$normalized"
        copyToClipboard(context, "Imo নম্বর", internationalPhone)

        val imoPackages = listOf("com.imo.android.imoim", "com.imo.android.imoimlite")
        val pm = context.packageManager

        // 1. Try direct deep link to Imo chat/profile if Imo is installed
        for (pkg in imoPackages) {
            val deepLinkIntent = Intent(Intent.ACTION_VIEW, Uri.parse("imo://chat/$internationalPhone")).apply {
                setPackage(pkg)
            }
            if (deepLinkIntent.resolveActivity(pm) != null) {
                runCatching {
                    context.startActivity(deepLinkIntent)
                    return
                }
            }
        }

        // 2. Try launching installed Imo app directly (with phone copied to clipboard)
        for (pkg in imoPackages) {
            val launchIntent = pm.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                runCatching {
                    context.startActivity(launchIntent)
                    onMessage("Imo খোলা হয়েছে — নম্বর ($internationalPhone) কপি করা আছে")
                    return
                }
            }
        }

        // 3. Fallback: try Play Store for Imo or inform user
        val storeIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=com.imo.android.imoim")
        )
        runCatching {
            context.startActivity(storeIntent)
            onMessage("Imo অ্যাপ নেই — নম্বর ($internationalPhone) কপি করা হয়েছে")
        }.onFailure {
            onMessage("Imo অ্যাপ পাওয়া যায়নি — নম্বর ($internationalPhone) কপি করা হয়েছে")
        }
    }

    fun openMessenger(
        context: Context,
        rawMessengerId: String,
        onMissingMessengerId: () -> Unit,
        onMessage: (String) -> Unit
    ) {
        val url = BengaliFormatters.formatMessengerUrl(rawMessengerId)
        if (url == null) {
            onMissingMessengerId()
            return
        }
        val pm = context.packageManager
        val messengerPackages = listOf("com.facebook.orca", "com.facebook.mlite")

        for (pkg in messengerPackages) {
            val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                setPackage(pkg)
            }
            if (appIntent.resolveActivity(pm) != null) {
                runCatching {
                    context.startActivity(appIntent)
                    return
                }
            }
        }

        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching {
            context.startActivity(webIntent)
        }.onFailure {
            onMessage("Messenger বা ব্রাউজার খোলা যায়নি")
        }
    }

    fun launchMessengerAppOnly(
        context: Context,
        onMessage: (String) -> Unit
    ) {
        val pm = context.packageManager
        val messengerPackages = listOf("com.facebook.orca", "com.facebook.mlite")
        for (pkg in messengerPackages) {
            val launchIntent = pm.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                runCatching {
                    context.startActivity(launchIntent)
                    return
                }
            }
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.messenger.com")))
        }.onFailure {
            onMessage("Messenger অ্যাপ বা ব্রাউজার খোলা যায়নি")
        }
    }

    private fun copyToClipboard(context: Context, label: String, text: String) {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        }
    }
}
