package com.app.ziplinesample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.cash.zipline.loader.asZiplineHttpClient
import com.app.host.App
import com.app.host.TravelAppManager
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val client = OkHttpClient()
        val manager = TravelAppManager(client.asZiplineHttpClient())

        // Note: Android Emulator needs 10.0.2.2 to access host localhost
        val manifestUrl = "http://10.0.2.2:8080/manifest.zipline.json"

        manager.loadZipline(manifestUrl)
        setContent {
            App(manager)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}