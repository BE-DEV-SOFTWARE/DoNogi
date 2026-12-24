package com.bereydev.donogi.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.R
import timber.log.Timber

fun Context.openBrowser(uri: String){
    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    ContextCompat.startActivity(this, browserIntent, null)
}

fun Context.openEmail() {
    val selectorIntent = Intent(Intent.ACTION_SENDTO).apply{
        data = Uri.parse("mailto:") // only email apps should handle this
    }
    val emailIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(BuildConfig.CONTACT_US_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, "")
        putExtra(Intent.EXTRA_TEXT, "")
        selector = selectorIntent
    }
    try {
        startActivity(emailIntent)
    } catch(e: ActivityNotFoundException) {
        try {
            startActivity(Intent.createChooser(emailIntent, this.getString(R.string.profile_send_email)))
        } catch(e: ActivityNotFoundException) {
            Timber.e(e)
            Toast.makeText(this,"EmailApp Error", Toast.LENGTH_LONG).show()
        }
    }
}

fun Context.findActivity(): Activity {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    throw IllegalStateException("no activity")
}
