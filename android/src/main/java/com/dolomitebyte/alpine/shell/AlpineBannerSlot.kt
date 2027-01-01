package com.dolomitebyte.alpine.shell

import android.app.Activity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

private val hosts = mutableMapOf<Int, AdView>()

/** One retained banner per activity, inset 20 dp on each side. */
@Composable
internal fun AlpineBannerSlot(
    adUnitId: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val adView = remember(activity, adUnitId) {
        val key = activity?.let(System::identityHashCode) ?: adUnitId.hashCode()
        hosts.getOrPut(key) {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                this.adUnitId = adUnitId
                loadAd(AdRequest.Builder().build())
            }
        }
    }
    DisposableEffect(adView) {
        onDispose {
            (adView.parent as? ViewGroup)?.removeView(adView)
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(androidx.compose.ui.graphics.Color(0x00000000))
            .testTag("alpine_banner_slot"),
    ) {
        AndroidView(
            factory = {
                (adView.parent as? ViewGroup)?.removeView(adView)
                FrameLayout(it).apply {
                    addView(
                        adView,
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                        ),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("alpine_banner_ad"),
        )
    }
}
