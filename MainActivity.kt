package com.visionx.mr

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt
import java.util.concurrent.Executors

private val Neon = Color(0xFF73E8FF)
private val Panel = Color(0xD9101D2B)
private val White = Color(0xFFF4FAFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        setContent { VisionXMRApp() }
    }
}

@Composable
private fun VisionXMRApp() {
    val context = LocalContext.current
    var cameraGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        cameraGranted = it
    }
    var showMenu by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(false) }
    var selectedWindow by remember { mutableStateOf<String?>(null) }
    var torch by remember { mutableStateOf(false) }
    var frontCamera by remember { mutableStateOf(false) }
    var immersive by remember { mutableStateOf(false) }
    var windowCount by remember { mutableIntStateOf(0) }

    MaterialTheme(colorScheme = darkColorScheme(primary = Neon, background = Color.Black, surface = Color(0xFF101D2B))) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            if (cameraGranted) {
                CameraBackground(frontCamera = frontCamera, torch = torch)
            } else {
                Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0xFF16394D), Color(0xFF050A12)))),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
                        Icon(Icons.Default.CameraAlt, null, tint = Neon, modifier = Modifier.size(54.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Camera access required", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("VISION X MR uses the camera as a live passthrough background.", color = White.copy(.7f))
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Allow camera") }
                    }
                }
            }

            // Camera tint and spatial HUD layer
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x55030A13), Color.Transparent, Color(0x99030A13)))))
            if (!immersive) {
                Column(Modifier.fillMaxSize().padding(start = 18.dp, end = 18.dp, top = 38.dp, bottom = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("VISION X", color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                            Text("MIXED REALITY", color = Neon, fontSize = 9.sp, letterSpacing = 3.sp)
                        }
                        StatusPill("CAMERA LIVE")
                        IconButton(onClick = { showControls = !showControls }) {
                            Icon(Icons.Default.Tune, "Controls", tint = Neon)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Your world,", color = White.copy(.78f), fontSize = 15.sp)
                            Text("with another layer.", color = White, fontSize = 24.sp, fontWeight = FontWeight.Light)
                        }
                        Box(Modifier.size(64.dp).border(1.dp, Neon.copy(.65f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ViewInAr, null, tint = Neon, modifier = Modifier.size(34.dp))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (showMenu) {
                        GlassPanel(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("SPATIAL APPS", color = Neon, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { showMenu = false }) { Icon(Icons.Default.Close, null, tint = White) }
                            }
                            val apps = listOf(
                                "YouTube" to Icons.Default.PlayCircle, "Gallery" to Icons.Default.PhotoLibrary,
                                "Browser" to Icons.Default.Language, "Music" to Icons.Default.MusicNote,
                                "Notes" to Icons.Default.StickyNote2, "3D Space" to Icons.Default.ViewInAr
                            )
                            LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.height(190.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(apps) { app ->
                                    Column(Modifier.fillMaxWidth().background(Color.White.copy(.07f), RoundedCornerShape(16.dp))
                                        .clickable { selectedWindow = app.first; showMenu = false; windowCount++ }
                                        .padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(app.second, null, tint = Neon, modifier = Modifier.size(27.dp))
                                        Spacer(Modifier.height(7.dp))
                                        Text(app.first, color = White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        DockButton("Apps", Icons.Default.Apps) { showMenu = !showMenu }
                        DockButton("Camera", Icons.Default.Cameraswitch) { frontCamera = !frontCamera }
                        DockButton("Flash", if (torch) Icons.Default.FlashOn else Icons.Default.FlashOff) { torch = !torch }
                        DockButton("Windows", Icons.Default.Layers) { selectedWindow = "Workspace"; windowCount++ }
                        DockButton("Immersive", Icons.Default.Fullscreen) { immersive = true }
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("VISION X  •  IMMERSIVE VIEW", color = Neon, letterSpacing = 2.sp)
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AllInclusive, null, tint = Neon, modifier = Modifier.size(76.dp))
                            Text("Look around your space", color = White, fontSize = 25.sp)
                            Text("Live camera passthrough is active", color = White.copy(.65f))
                        }
                    }
                    Button(onClick = { immersive = false }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Exit immersive view") }
                }
            }

            if (selectedWindow != null && !immersive) {
                FloatingAppWindow(title = selectedWindow!!, onClose = { selectedWindow = null })
            }
            if (showControls && !immersive) {
                GlassPanel(Modifier.align(Alignment.TopEnd).padding(top = 94.dp, end = 16.dp).width(265.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("CONTROL CENTER", color = Neon, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { showControls = false }) { Icon(Icons.Default.Close, null, tint = White) }
                    }
                    SettingRow("Camera", if (cameraGranted) "Active" else "Off")
                    SettingRow("Windows opened", windowCount.toString())
                    SettingRow("Display", "Spatial overlay")
                    Text("Quick actions", color = White.copy(.7f), fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { frontCamera = !frontCamera }, label = { Text("Flip camera") })
                        AssistChip(onClick = { showMenu = true; showControls = false }, label = { Text("Apps") })
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraBackground(frontCamera: Boolean, torch: Boolean) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    DisposableEffect(frontCamera, torch) {
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            val provider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val selector = if (frontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
            try {
                provider.unbindAll()
                val camera = provider.bindToLifecycle(lifecycleOwner, selector, preview)
                if (!frontCamera && camera.cameraInfo.hasFlashUnit()) camera.cameraControl.enableTorch(torch)
            } catch (_: Exception) { }
        }
        cameraProviderFuture.addListener(listener, executor)
        onDispose { try { cameraProviderFuture.get().unbindAll() } catch (_: Exception) { } }
    }
    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}

@Composable
private fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.shadow(20.dp, RoundedCornerShape(24.dp))
        .background(Panel, RoundedCornerShape(24.dp))
        .border(1.dp, Color.White.copy(.24f), RoundedCornerShape(24.dp))
        .padding(14.dp), content = content)
}

@Composable
private fun StatusPill(text: String) {
    Row(Modifier.background(Color(0xAA092536), CircleShape).border(1.dp, Neon.copy(.5f), CircleShape).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).background(Color(0xFF55F2A6), CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Neon, fontSize = 9.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun DockButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }.padding(5.dp)) {
        Box(Modifier.size(46.dp).background(Color(0xBB102337), CircleShape).border(1.dp, Neon.copy(.35f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Neon, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = White, fontSize = 9.sp)
    }
}

@Composable
private fun SettingRow(name: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(name, color = White.copy(.7f), fontSize = 12.sp)
        Text(value, color = White, fontSize = 12.sp)
    }
}

@Composable
private fun FloatingAppWindow(title: String, onClose: () -> Unit) {
    var dx by remember { mutableFloatStateOf(0f) }
    var dy by remember { mutableFloatStateOf(0f) }
    GlassPanel(Modifier.align(Alignment.Center).offset { IntOffset(dx.roundToInt(), dy.roundToInt()) }
        .widthIn(min = 260.dp, max = 340.dp)
        .pointerInput(Unit) {
            detectDragGestures { change, drag ->
                change.consume()
                dx += drag.x
                dy += drag.y
            }
        }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title.uppercase(), color = Neon, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = White) }
        }
        HorizontalDivider(color = Color.White.copy(.2f))
        Spacer(Modifier.height(12.dp))
        when (title) {
            "YouTube" -> {
                Icon(Icons.Default.PlayCircle, null, tint = Neon, modifier = Modifier.size(48.dp).align(Alignment.CenterHorizontally))
                Text("Video screen", color = White, fontSize = 17.sp)
                Text("A real video provider/player integration is not included in this first native build.", color = White.copy(.65f), fontSize = 11.sp)
            }
            "Gallery" -> Text("Gallery window is ready for Android photo picker integration.", color = White)
            "Browser" -> Text("Browser window shell. A secure browser view can be added as a separate module.", color = White)
            "Music" -> Text("Music workspace", color = White)
            "Notes" -> Text("Spatial notes workspace", color = White)
            "3D Space" -> {
                Icon(Icons.Default.ViewInAr, null, tint = Neon, modifier = Modifier.size(56.dp).align(Alignment.CenterHorizontally))
                Text("3D scene workspace", color = White)
            }
            else -> Text("Move this floating panel by dragging its surface.", color = White)
        }
    }
}
