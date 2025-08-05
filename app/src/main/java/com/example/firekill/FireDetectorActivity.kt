package com.example.firekill

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel

class FireDetectorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🛡️ Try-catch block added to catch potential crashes
        try {
            setContent {
                FireDetectionScreen()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CameraFeed(streamUrl: String, modifier: Modifier = Modifier) {
    var isLoading by remember { mutableStateOf(true) }

    Box(modifier) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    loadUrl(streamUrl)
                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .border(5.dp, Color(0xFF673AB7))
                .padding(4.dp)
        )

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp),
                color = Color(0xFF673AB7)
            )
        }
    }
}

@Composable
fun FireDetectionScreen(viewModel: FirebaseViewModel = viewModel()) {
    val fireStatus by viewModel.fireStatus.collectAsState()
    val gasStatus by viewModel.gasStatus.collectAsState()
    val obstacleStatus by viewModel.obstacleStatus.collectAsState()
    val ledStatus by viewModel.ledStatus.collectAsState()


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Fire Detection System 🔥",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        item {
            Image(
                painter = if (fireStatus == "Fire Detected")
                    painterResource(id = R.drawable.fire_alert)
                else painterResource(id = R.drawable.safe),
                contentDescription = "Fire Status",
                modifier = Modifier
                    .size(90.dp)
                    .padding(bottom = 14.dp)
            )
        }

        item {
            CameraFeed(streamUrl = "http://192.168.0.132/stream")
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text(
                text = "Manual Navigation Control",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF212121),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { viewModel.sendControlCommand("Forward") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                ) {
                    Text("⬆️")
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Button(
                    onClick = { viewModel.sendControlCommand("Left") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                ) {
                    Text("⬅️")
                }
                Button(
                    onClick = { viewModel.sendControlCommand("Stop") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("⏹️")
                }
                Button(
                    onClick = { viewModel.sendControlCommand("Right") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                ) {
                    Text("➡️")
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { viewModel.sendControlCommand("Backward") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                ) {
                    Text("⬇️")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        item {
            StatusCard("Fire Status", if (fireStatus == "Fire Detected") "🔥 Fire Detected" else "✅ Fire Not Detected")
            StatusCard("Gas Status", if (gasStatus == "Gas Leak detected! Buzzer ON.") "⚠️ Gas Leak Detected! Buzzer ON." else "✅ No Gas Detected. Buzzer OFF.")
            StatusCard("Obstacle Status", if (obstacleStatus == "Obstacle detected, checking sides...") "🚧 Obstacle detected" else "✅ Path is Clear")
            StatusCard("LED Status", if (ledStatus == "On") "💡 LED is On" else "💡 LED is Off")
        }
    }
}

@Composable
fun StatusCard(label: String, value: String) {
    val backgroundColor = when (label) {
        "Fire Status" -> Color(0xFFFFEBEE)
        "Gas Status" -> Color(0xFFFFF9C4)
        "Obstacle Status" -> Color(0xFFBBDEFB)
        "LED Status" -> Color(0xFFDCEDC8)
        else -> Color.White
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.5.dp, Color(0xFF673AB7), shape = MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF212121)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }
    }
}
