package com.app.host

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.cash.zipline.Zipline
import app.cash.zipline.ZiplineService
import app.cash.zipline.loader.DefaultFreshnessCheckerNotFresh
import app.cash.zipline.loader.FreshnessChecker
import app.cash.zipline.loader.LoadResult
import app.cash.zipline.loader.ManifestVerifier
import app.cash.zipline.loader.ZiplineHttpClient
import app.cash.zipline.loader.ZiplineLoader
import com.app.schema.TravelWidget
import com.app.schema.UiNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class TravelAppManager(private val httpClient: ZiplineHttpClient) {
    private val scope = CoroutineScope(Dispatchers.Main)
    val uiState = MutableStateFlow<UiNode?>(null)
    val errorState = MutableStateFlow<String?>(null)
    val loadingState = MutableStateFlow(false)

    fun loadZipline(manifestUrl: String) {
        scope.launch {
            try {
                loadingState.value = true
                errorState.value = null

                println("[Host] Loading Zipline from: $manifestUrl")

                val loader = ZiplineLoader(
                    dispatcher = Dispatchers.Main,
                    manifestVerifier = ManifestVerifier.NO_SIGNATURE_CHECKS,
                    httpClient = httpClient
                )

                val result = loader.loadOnce(
                    applicationName = "travel_widget",
                    freshnessChecker = DefaultFreshnessCheckerNotFresh,
                    manifestUrl = manifestUrl
                )

                when (result) {
                    is LoadResult.Success -> {
                        println("[Host] ✓ Zipline loaded successfully")
                        val zipline = result.zipline

                        println("[Host] Taking TravelWidget service...")
                        val widget = zipline.take<TravelWidget>("TravelWidgetService")

                        println("[Host] Calling getFlightSearchUi()...")
                        val ui = widget.getFlightSearchUi()

                        println("[Host] ✓ UI received: ${ui::class.simpleName}")
                        uiState.value = ui
                    }

                    is LoadResult.Failure -> {
                        val msg = "Load failed: ${result.exception.message}"
                        println("[Host] ✗ $msg")
                        errorState.value = msg
                        result.exception.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                val msg = "Error: ${e.message}"
                println("[Host] ✗ $msg")
                errorState.value = msg
                e.printStackTrace()
            } finally {
                loadingState.value = false
            }
        }
    }
}

@Composable
fun App(manager: TravelAppManager?) {
    MaterialTheme {
        val state by manager?.uiState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
        val error by manager?.errorState?.collectAsState() ?: remember { mutableStateOf(null) }
        val loading by manager?.loadingState?.collectAsState() ?: remember { mutableStateOf(false) }

        Column(modifier = Modifier.padding(16.dp)) {
            Text("Travel Host App", style = MaterialTheme.typography.h4)
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    manager?.loadZipline("http://10.0.2.2:8080/manifest.zipline.json")
                },
                enabled = !loading
            ) {
                Text(if (loading) "Loading..." else "Load Zipline UI")
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                loading -> {
                    CircularProgressIndicator()
                    Text("Loading Zipline code...")
                }
                error != null -> {
                    Card(
                        backgroundColor = MaterialTheme.colors.error,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Error:",
                                style = MaterialTheme.typography.h6,
                                color = MaterialTheme.colors.onError
                            )
                            Text(error ?: "", color = MaterialTheme.colors.onError)
                        }
                    }
                }
                state != null -> {
                    Card(
                        elevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            RenderUiNode(state!!)
                        }
                    }
                }
                else -> {
                    Text("Press button to load remote UI")
                }
            }
        }
    }
}

// Iterative rendering to avoid recursion entirely
@Composable
fun RenderUiNode(node: UiNode, depth: Int = 0) {
    if (depth > 20) {
        Text("⚠️ Max depth", color = MaterialTheme.colors.error)
        return
    }

    when (node) {
        is UiNode.Column -> {
            Column {
                node.children.forEach { child ->
                    RenderUiNode(child, depth + 1)
                }
            }
        }

        is UiNode.Row -> {
            Row(modifier = Modifier.fillMaxWidth()) {
                node.children.forEach { child ->
                    Box(modifier = Modifier.weight(1f).padding(4.dp)) {
                        RenderUiNode(child, depth + 1)
                    }
                }
            }
        }

        is UiNode.Text -> {
            val style = when (node.style) {
                "h1" -> MaterialTheme.typography.h4
                "h2" -> MaterialTheme.typography.h5
                "h3" -> MaterialTheme.typography.h6
                else -> MaterialTheme.typography.body1
            }
            Text(
                text = node.text,
                style = style,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        is UiNode.Button -> {
            Button(
                onClick = { println("Action: ${node.actionId}") },
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(node.text)
            }
        }

        is UiNode.Image -> {
            Card(
                elevation = 2.dp,
                modifier = Modifier.padding(4.dp).fillMaxWidth().height(150.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("[Image: ${node.url}]")
                }
            }
        }

        is UiNode.Card -> {
            Card(
                elevation = 4.dp,
                modifier = Modifier.padding(8.dp).fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    RenderUiNode(node.content, depth + 1)
                }
            }
        }
    }
}