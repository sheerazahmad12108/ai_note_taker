package com.example.ainotetaker.components

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ainotetaker.R
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun BannerAdView(modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            val adView = AdView(context)
            adView.setAdSize(AdSize.SMART_BANNER)
            adView.adUnitId =
                context.resources.getString(R.string.banner_id_testing) // Test ad unit ID
            val adListener = object : AdListener() {
                override fun onAdLoaded() {
                    Log.d("AdMob", "✅ Ad Loaded")
                    Toast.makeText(context, "Ad Loaded", Toast.LENGTH_SHORT).show()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e("AdMob", "❌ Ad Failed: ${error.message}")
                    Toast.makeText(context, "Ad Failed: ${error.message}", Toast.LENGTH_SHORT).show()
                }

                override fun onAdOpened() {
                    Log.d("AdMob", "Ad Opened")
                }

                override fun onAdClicked() {
                    Log.d("AdMob", "Ad Clicked")
                }

                override fun onAdClosed() {
                    Log.d("AdMob", "Ad Closed")
                }
            }
//            adListener.onAdLoaded()
            adView.loadAd(AdRequest.Builder().build())
            adView
        },
        modifier = modifier
            .fillMaxWidth()
//            .height(50.dp)
    )
}
