@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.mitsuk3.windesk

import android.Manifest
import android.app.Activity
import android.app.ActivityOptions
import android.app.KeyguardManager
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import android.graphics.Bitmap
import android.webkit.MimeTypeMap
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private val DesktopNavy = Color(0xFF071426)
private val WindowBackground = Color(0xF21D1E22)
private val TitleBackground = Color(0xFF202126)
private val WindowsBlue = Color(0xFF1683D8)
private val PrimaryText = Color(0xFFF3F4F6)
private val SecondaryText = Color(0xFFB7BBC4)

class MainActivity : FragmentActivity() {
    fun authenticateWinDesk(
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onUseDeviceCredential: () -> Unit
    ) {
        val keyguard = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (!keyguard.isDeviceSecure) {
            onError("Configure primeiro um PIN, padrão ou senha nas configurações de bloqueio do Android.")
            return
        }

        val allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val canAuthenticate = BiometricManager.from(this).canAuthenticate(allowed)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
            onError("A autenticação segura não está disponível. Verifique o bloqueio de tela do POCO X7.")
            return
        }

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                val credentialFallbackErrors = setOf(
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                    BiometricPrompt.ERROR_NO_BIOMETRICS,
                    BiometricPrompt.ERROR_HW_NOT_PRESENT,
                    BiometricPrompt.ERROR_HW_UNAVAILABLE,
                    BiometricPrompt.ERROR_LOCKOUT,
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT
                )
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R && errorCode in credentialFallbackErrors) {
                    onUseDeviceCredential()
                } else if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_CANCELED) {
                    onError(errString.toString())
                }
            }
        }

        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), callback)
        val infoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Desbloquear WinDesk")
            .setSubtitle("Confirme sua identidade com a segurança do POCO X7")
            .setDescription("Use sua biometria ou a credencial de bloqueio do Android.")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            infoBuilder.setAllowedAuthenticators(allowed)
        } else {
            infoBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .setNegativeButtonText("Usar PIN ou senha")
        }
        try {
            prompt.authenticate(infoBuilder.build())
        } catch (error: Exception) {
            onError("Não foi possível abrir a autenticação do Android: ${error.message ?: "erro desconhecido"}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.rgb(15, 20, 29)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.hide(android.view.WindowInsets.Type.statusBars())
        } else {
            @Suppress("DEPRECATION")
            window.setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN, android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = WindowsBlue,
                background = DesktopNavy,
                surface = WindowBackground,
                onPrimary = Color.White,
                onBackground = PrimaryText,
                onSurface = PrimaryText
            )) { WinDeskDesktop() }
        }
    }
}

private enum class WindowKind { EXPLORER, BROWSER, SETTINGS, RECYCLE }
private data class DesktopWindow(
    val id: Long,
    val kind: WindowKind,
    val title: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val minimized: Boolean = false,
    val maximized: Boolean = false
)
private data class InstalledApp(val label: String, val packageName: String, val icon: Drawable)
private data class StorageEntry(val file: File, val directory: Boolean, val size: Long, val modified: Long)

private fun installedApps(context: Context): List<InstalledApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL).mapNotNull { info ->
        val activity = info.activityInfo ?: return@mapNotNull null
        if (activity.packageName == context.packageName) return@mapNotNull null
        try { InstalledApp(info.loadLabel(pm).toString(), activity.packageName, info.loadIcon(pm)) }
        catch (_: Exception) { null }
    }.distinctBy { it.packageName }.sortedBy { it.label.lowercase(Locale.ROOT) }
}

private fun hasStorageAccess(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    }
}

private fun isXiaomiFamily(): Boolean {
    val maker = Build.MANUFACTURER.orEmpty()
    val brand = Build.BRAND.orEmpty()
    return maker.contains("xiaomi", true) || brand.contains("xiaomi", true) || brand.contains("poco", true) || brand.contains("redmi", true)
}

private fun floatingOptions(context: Context): Bundle? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return null
    val freeform = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
    if (!freeform && !isXiaomiFamily()) return null
    val dm = context.resources.displayMetrics
    val mx = (dm.widthPixels * .07f).roundToInt()
    val my = (dm.heightPixels * .12f).roundToInt()
    return try {
        ActivityOptions.makeBasic().setLaunchBounds(Rect(mx, my, dm.widthPixels - mx, dm.heightPixels - my)).toBundle()
    } catch (_: Exception) { null }
}

@Composable
private fun WinDeskDesktop() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("windesk-desktop", Context.MODE_PRIVATE) }
    val apps = remember { mutableStateListOf<InstalledApp>() }
    val windows = remember { mutableStateListOf<DesktopWindow>() }
    var pinned by remember { mutableStateOf(prefs.getStringSet("pinned", emptySet())?.toSet() ?: emptySet()) }
    var startOpen by remember { mutableStateOf(false) }
    var quickPanel by remember { mutableStateOf(false) }
    var nextWindowId by remember { mutableStateOf(1L) }
    var autoFloating by remember { mutableStateOf(prefs.getBoolean("auto_floating", true)) }
    var lockScreenEnabled by remember { mutableStateOf(prefs.getBoolean("lockscreen_enabled", true)) }
    var desktopLocked by remember { mutableStateOf(false) }
    var showSecureSetup by remember { mutableStateOf(false) }
    var securityMessage by remember { mutableStateOf<String?>(null) }
    var storageGranted by remember { mutableStateOf(hasStorageAccess(context)) }
    var fileRefresh by remember { mutableStateOf(0) }
    var settingsPage by remember { mutableStateOf("Sistema") }
    var clock by remember { mutableStateOf(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date())) }
    var date by remember { mutableStateOf(DateFormat.getDateInstance(DateFormat.SHORT).format(Date())) }

    LaunchedEffect(Unit) {
        apps.clear()
        apps.addAll(installedApps(context))
        while (true) {
            clock = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date())
            date = DateFormat.getDateInstance(DateFormat.SHORT).format(Date())
            delay(15_000)
        }
    }

    val storageSettings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        storageGranted = hasStorageAccess(context)
        fileRefresh++
    }
    val legacyStoragePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        storageGranted = hasStorageAccess(context)
        fileRefresh++
    }
    val homeRoleRequest = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    val deviceCredentialLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            desktopLocked = false
        } else {
            securityMessage = "A confirmação não foi concluída. O WinDesk continua bloqueado."
        }
    }

    fun requestStorage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}"))
            try { storageSettings.launch(intent) }
            catch (_: Exception) { storageSettings.launch(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
        } else {
            val permissions = mutableListOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) permissions += Manifest.permission.WRITE_EXTERNAL_STORAGE
            legacyStoragePermission.launch(permissions.toTypedArray())
        }
    }

    fun requestDefaultLauncher() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                    homeRoleRequest.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                } else {
                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            } else {
                context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        } catch (_: Exception) {
            Toast.makeText(context, "Abra Configurações do Android e escolha WinDesk como app de início.", Toast.LENGTH_LONG).show()
        }
    }

    fun requestDesktopLock() {
        startOpen = false
        quickPanel = false
        if (!lockScreenEnabled) {
            Toast.makeText(context, "Ative a tela de bloqueio do WinDesk nas Configurações.", Toast.LENGTH_LONG).show()
            return
        }
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (!keyguard.isDeviceSecure) {
            showSecureSetup = true
            return
        }
        desktopLocked = true
    }

    fun openExternal(app: InstalledApp) {
        val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
        if (launch == null) {
            Toast.makeText(context, "Não foi possível abrir ${app.label}.", Toast.LENGTH_SHORT).show(); return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            val options = if (autoFloating) floatingOptions(context) else null
            if (options != null) context.startActivity(launch, options) else context.startActivity(launch)
        } catch (_: Exception) {
            try { context.startActivity(launch) }
            catch (_: Exception) { Toast.makeText(context, "Falha ao abrir ${app.label}.", Toast.LENGTH_SHORT).show() }
        }
        startOpen = false
    }

    fun addWindow(kind: WindowKind, title: String, screenWidth: Float, screenHeight: Float) {
        val width = minOf(760f, (screenWidth - 46f).coerceAtLeast(320f))
        val height = minOf(470f, (screenHeight - 65f).coerceAtLeast(220f))
        val id = nextWindowId++
        windows.add(DesktopWindow(id, kind, title, (screenWidth - width) / 2f + (windows.size % 3) * 12f,
            (screenHeight - height) / 2f + (windows.size % 3) * 10f, width, height))
        startOpen = false
        quickPanel = false
    }

    fun pinApp(app: InstalledApp) {
        pinned = pinned + app.packageName
        prefs.edit().putStringSet("pinned", pinned).apply()
    }

    fun unpinApp(app: InstalledApp) {
        pinned = pinned - app.packageName
        prefs.edit().putStringSet("pinned", pinned).apply()
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(DesktopNavy)) {
        val screenWidth = maxWidth.value
        val screenHeight = maxHeight.value
        WindowsWallpaper(Modifier.fillMaxSize())

        Column(Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DesktopShortcut("Este PC", "pc") { addWindow(WindowKind.EXPLORER, "Explorador de Arquivos", screenWidth, screenHeight) }
            DesktopShortcut("Lixeira", "trash") { addWindow(WindowKind.RECYCLE, "Lixeira", screenWidth, screenHeight) }
            DesktopShortcut("Microsoft Edge", "edge") { addWindow(WindowKind.BROWSER, "Microsoft Edge", screenWidth, screenHeight) }
            DesktopShortcut("Configurações", "settings") { settingsPage = "Sistema"; addWindow(WindowKind.SETTINGS, "Configurações", screenWidth, screenHeight) }
            pinned.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }.forEach { app ->
                AppShortcut(app) { openExternal(app) }
            }
        }

        windows.toList().forEachIndexed { index, win ->
            if (!win.minimized) {
                WindowsWindow(
                    window = win, layer = index.toFloat() + 1f,
                    screenWidth = screenWidth, screenHeight = screenHeight - 48f,
                    onFocus = { val old = windows.firstOrNull { it.id == win.id }; if (old != null) { windows.remove(old); windows.add(old) } },
                    onMove = { dx, dy -> updateWindow(windows, win.id) { it.copy(x = (it.x + dx).coerceIn(0f, (screenWidth - it.width).coerceAtLeast(0f)), y = (it.y + dy).coerceIn(0f, (screenHeight - 48f - 35f).coerceAtLeast(0f))) } },
                    onResize = { dx, dy -> updateWindow(windows, win.id) { it.copy(width = (it.width + dx).coerceIn(320f, (screenWidth - it.x).coerceAtLeast(320f)), height = (it.height + dy).coerceIn(210f, (screenHeight - 48f - it.y).coerceAtLeast(210f))) } },
                    onMinimize = { updateWindow(windows, win.id) { it.copy(minimized = true) } },
                    onMaximize = { updateWindow(windows, win.id) { if (it.maximized) it.copy(maximized = false, x = (screenWidth - it.width) / 2, y = (screenHeight - it.height) / 2) else it.copy(maximized = true, x = 4f, y = 4f, width = screenWidth - 8f, height = screenHeight - 56f) } },
                    onClose = { windows.removeAll { it.id == win.id } }
                ) {
                    when (win.kind) {
                        WindowKind.EXPLORER -> WindowsExplorer(storageGranted, fileRefresh, onRequestStorage = ::requestStorage)
                        WindowKind.BROWSER -> EdgeBrowser()
                        WindowKind.SETTINGS -> WindowsSettings(
                            page = settingsPage, onPage = { settingsPage = it },
                            autoFloating = autoFloating,
                            onAutoFloating = { autoFloating = it; prefs.edit().putBoolean("auto_floating", it).apply() },
                            storageGranted = storageGranted,
                            onStorage = ::requestStorage,
                            onHomeLauncher = ::requestDefaultLauncher,
                            lockScreenEnabled = lockScreenEnabled,
                            onLockScreenEnabled = { enabled ->
                                lockScreenEnabled = enabled
                                prefs.edit().putBoolean("lockscreen_enabled", enabled).apply()
                            },
                            onPreviewLock = ::requestDesktopLock
                        )
                        WindowKind.RECYCLE -> RecycleBin()
                    }
                }
            }
        }

        if (startOpen) {
            WindowsStartMenu(
                apps = apps, pinned = pinned,
                onOpenExplorer = { addWindow(WindowKind.EXPLORER, "Explorador de Arquivos", screenWidth, screenHeight) },
                onOpenBrowser = { addWindow(WindowKind.BROWSER, "Microsoft Edge", screenWidth, screenHeight) },
                onOpenSettings = { settingsPage = "Sistema"; addWindow(WindowKind.SETTINGS, "Configurações", screenWidth, screenHeight) },
                onLaunch = ::openExternal,
                onPin = ::pinApp,
                onUnpin = ::unpinApp,
                onLock = ::requestDesktopLock,
                maxHeight = (screenHeight - 62f).coerceAtLeast(200f).dp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 56.dp)
            )
        }

        if (quickPanel) {
            WindowsQuickPanel(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 56.dp),
                onSettings = { settingsPage = "Sistema"; addWindow(WindowKind.SETTINGS, "Configurações", screenWidth, screenHeight); quickPanel = false },
                onLock = ::requestDesktopLock
            )
        }

        WindowsTaskbar(
            clock = clock, date = date, startOpen = startOpen,
            windows = windows,
            onStart = { startOpen = !startOpen; quickPanel = false },
            onExplorer = { addWindow(WindowKind.EXPLORER, "Explorador de Arquivos", screenWidth, screenHeight) },
            onBrowser = { addWindow(WindowKind.BROWSER, "Microsoft Edge", screenWidth, screenHeight) },
            onSettings = { settingsPage = "Sistema"; addWindow(WindowKind.SETTINGS, "Configurações", screenWidth, screenHeight) },
            onQuick = { quickPanel = !quickPanel; startOpen = false },
            onLock = ::requestDesktopLock,
            onWindow = { id ->
                val w = windows.firstOrNull { it.id == id }
                if (w != null) {
                    updateWindow(windows, id) { it.copy(minimized = !it.minimized) }
                    val restored = windows.firstOrNull { it.id == id }
                    if (restored != null && !restored.minimized) { windows.remove(restored); windows.add(restored) }
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        LaunchedEffect(desktopLocked) {
            if (desktopLocked) windowFlagsSecure(context, true) else windowFlagsSecure(context, false)
        }
        BackHandler(enabled = desktopLocked) { /* Bloqueio do WinDesk: não fecha com Voltar. */ }
        AnimatedVisibility(
            visible = desktopLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize().zIndex(1000f)
        ) {
            WindowsLockScreen(
                clock = clock,
                date = date,
                onUnlock = {
                    val activity = context.findActivity() as? MainActivity
                    activity?.authenticateWinDesk(
                        onSuccess = { desktopLocked = false },
                        onError = { securityMessage = it },
                        onUseDeviceCredential = {
                            val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
                            val credentialIntent = keyguard.createConfirmDeviceCredentialIntent(
                                "Desbloquear WinDesk", "Confirme o bloqueio de tela do POCO X7"
                            )
                            if (credentialIntent != null) {
                                try {
                                    deviceCredentialLauncher.launch(credentialIntent)
                                } catch (_: Exception) {
                                    securityMessage = "Não foi possível abrir a confirmação de credenciais do Android."
                                }
                            } else {
                                securityMessage = "Configure um PIN, padrão ou senha nas configurações do Android."
                            }
                        }
                    )
                }
            )
        }
        if (showSecureSetup) {
            AlertDialog(
                onDismissRequest = { showSecureSetup = false },
                containerColor = Color(0xFF303138),
                title = { Text("Configure o bloqueio do Android", color = PrimaryText) },
                text = { Text("Para proteger o WinDesk, configure primeiro um PIN, padrão ou senha nas configurações de segurança do POCO X7. A biometria e a credencial serão verificadas pelo Android.", color = SecondaryText) },
                confirmButton = {
                    TextButton(onClick = {
                        showSecureSetup = false
                        try { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) } catch (_: Exception) { }
                    }) { Text("Abrir segurança") }
                },
                dismissButton = { TextButton(onClick = { showSecureSetup = false }) { Text("Cancelar") } }
            )
        }
        if (securityMessage != null) {
            AlertDialog(
                onDismissRequest = { securityMessage = null },
                containerColor = Color(0xFF303138),
                title = { Text("Autenticação", color = PrimaryText) },
                text = { Text(securityMessage ?: "", color = SecondaryText) },
                confirmButton = { TextButton(onClick = { securityMessage = null }) { Text("OK") } }
            )
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

private fun windowFlagsSecure(context: Context, enabled: Boolean) {
    val activity = context.findActivity() ?: return
    if (enabled) activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
    else activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
}

private fun updateWindow(list: MutableList<DesktopWindow>, id: Long, transform: (DesktopWindow) -> DesktopWindow) {
    val i = list.indexOfFirst { it.id == id }
    if (i >= 0) list[i] = transform(list[i])
}

@Composable
private fun WindowsLockScreen(
    clock: String,
    date: String,
    onUnlock: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color(0xFF071426))) {
        WindowsWallpaper(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color(0x77040A13)))
        Column(
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(date, color = Color.White.copy(alpha = 0.92f), fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Text(clock, color = Color.White, fontSize = 76.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.size(76.dp).clip(CircleShape)
                    .background(Color(0x553D76B8)).border(1.dp, Color(0x668DC7FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
            }
            Text("Este PC", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 10.dp))
            Text("WinDesk", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp,
                modifier = Modifier.padding(top = 3.dp))
            Button(
                onClick = onUnlock,
                modifier = Modifier.padding(top = 22.dp).widthIn(min = 190.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0878D1))
            ) {
                Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                Text("  Desbloquear", fontSize = 12.sp)
            }
            Text(
                "A identidade será confirmada pelo Android usando a biometria ou o PIN do aparelho.",
                color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 330.dp).padding(top = 14.dp)
            )
        }
        Text(
            "A tela de bloqueio do dispositivo continua protegida pelo Android",
            color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)
        )
    }
}

@Composable
private fun WindowsWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(Brush.linearGradient(listOf(Color(0xFF050C18), Color(0xFF102A50), Color(0xFF071020)), Offset.Zero, Offset(size.width, size.height)))
        val c = Offset(size.width * .57f, size.height * .50f)
        drawCircle(Brush.radialGradient(listOf(Color(0xAA166BC2), Color(0x554080D7), Color.Transparent), c, size.width * .66f), size.width * .66f, c)
        rotate(-23f, c) {
            val p = Path().apply {
                moveTo(size.width * .24f, size.height * .78f)
                cubicTo(size.width * .36f, size.height * .18f, size.width * .72f, size.height * .92f, size.width * .91f, size.height * .28f)
                cubicTo(size.width * .80f, size.height * .92f, size.width * .46f, size.height * .22f, size.width * .24f, size.height * .78f)
                close()
            }
            drawPath(p, Brush.linearGradient(listOf(Color(0xBB0B4D9A), Color(0xDD2C7FDE), Color(0x99112D69))))
            drawPath(p, Color(0x665BAAFF), style = Stroke(2.dp.toPx()))
        }
    }
}

@Composable
private fun WinLogo(modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.size(width = 10.dp, height = 9.dp).background(Color(0xFF38A4F7)))
            Box(Modifier.size(width = 10.dp, height = 9.dp).background(Color(0xFF38A4F7)))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.size(width = 10.dp, height = 9.dp).background(Color(0xFF38A4F7)))
            Box(Modifier.size(width = 10.dp, height = 9.dp).background(Color(0xFF38A4F7)))
        }
    }
}

@Composable
private fun DesktopShortcut(label: String, kind: String, onClick: () -> Unit) {
    Column(Modifier.width(72.dp).clip(RoundedCornerShape(5.dp)).combinedClickable(onClick = onClick).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        when (kind) {
            "pc" -> Icon(Icons.Filled.Computer, null, tint = Color(0xFF8DD0FF), modifier = Modifier.size(30.dp))
            "trash" -> Icon(Icons.Filled.Delete, null, tint = Color(0xFFCAD5E2), modifier = Modifier.size(29.dp))
            "settings" -> Icon(Icons.Filled.Settings, null, tint = Color(0xFFB6D6F5), modifier = Modifier.size(29.dp))
            else -> Box(Modifier.size(29.dp).clip(CircleShape).background(Brush.sweepGradient(listOf(Color(0xFF3BC4A0), Color(0xFF258AE0), Color(0xFF3BC4A0)))), contentAlignment = Alignment.Center) { Text("e", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
        }
        Text(label, color = Color.White, fontSize = 9.sp, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppShortcut(app: InstalledApp, onClick: () -> Unit) {
    val icon = remember(app.packageName) { DrawableToBitmap.toBitmapCompat(app.icon) }
    Column(Modifier.width(72.dp).clip(RoundedCornerShape(5.dp)).combinedClickable(onClick = onClick).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(icon.asImageBitmap(), app.label, Modifier.size(29.dp))
        Text(app.label, color = Color.White, fontSize = 9.sp, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

private object DrawableToBitmap {
    fun toBitmapCompat(drawable: Drawable): Bitmap {
        val w = drawable.intrinsicWidth.coerceIn(1, 96)
        val h = drawable.intrinsicHeight.coerceIn(1, 96)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}

@Composable
private fun WindowsWindow(
    window: DesktopWindow,
    layer: Float,
    screenWidth: Float,
    screenHeight: Float,
    onFocus: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        Modifier.offset(window.x.dp, window.y.dp).width(window.width.dp).height(window.height.dp)
            .zIndex(layer).shadow(22.dp, RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp))
            .background(WindowBackground).border(1.dp, Color(0x775A5B60), RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onFocus)
    ) {
        val density = LocalDensity.current.density
        Row(Modifier.fillMaxWidth().height(36.dp).background(TitleBackground)
            .pointerInput(window.id, window.maximized) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    if (!window.maximized) onMove(dragAmount.x / density, dragAmount.y / density)
                }
            }.padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            when (window.kind) {
                WindowKind.EXPLORER -> Icon(Icons.Filled.Folder, null, tint = Color(0xFFFFD15C), modifier = Modifier.size(17.dp))
                WindowKind.BROWSER -> Text("e", color = Color(0xFF28C7B7), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                WindowKind.SETTINGS -> Icon(Icons.Filled.Settings, null, tint = Color(0xFFB6C8DE), modifier = Modifier.size(16.dp))
                WindowKind.RECYCLE -> Icon(Icons.Filled.Delete, null, tint = Color(0xFFB6C8DE), modifier = Modifier.size(16.dp))
            }
            Text(window.title, color = PrimaryText, fontSize = 11.sp, modifier = Modifier.weight(1f).padding(start = 8.dp), maxLines = 1)
            IconButton(onClick = onMinimize, modifier = Modifier.size(34.dp)) { Icon(Icons.Filled.Minimize, "Minimizar", tint = SecondaryText, modifier = Modifier.size(15.dp)) }
            IconButton(onClick = onMaximize, modifier = Modifier.size(34.dp)) { Icon(Icons.Filled.MoreHoriz, "Maximizar", tint = SecondaryText, modifier = Modifier.size(17.dp)) }
            IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) { Text("×", color = PrimaryText, fontSize = 22.sp) }
        }
        Box(Modifier.fillMaxSize().background(Color(0xFF191A1F))) {
            content()
            Box(Modifier.align(Alignment.BottomEnd).size(19.dp).pointerInput(window.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onResize(dragAmount.x / density, dragAmount.y / density)
                }
            }) {
                Canvas(Modifier.fillMaxSize()) {
                    val color = Color(0xFF8C929C)
                    for (i in 0..2) {
                        val inset = (i * 4 + 5).dp.toPx()
                        drawLine(color, Offset(size.width - inset, size.height), Offset(size.width, size.height - inset), 1.dp.toPx())
                    }
                }
            }
        }
    }
}

@Composable
private fun WindowsStartMenu(
    apps: List<InstalledApp>, pinned: Set<String>,
    onOpenExplorer: () -> Unit, onOpenBrowser: () -> Unit, onOpenSettings: () -> Unit,
    onLaunch: (InstalledApp) -> Unit, onPin: (InstalledApp) -> Unit, onUnpin: (InstalledApp) -> Unit,
    onLock: () -> Unit, maxHeight: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val appSnapshot = apps.toList()
    val visible = remember(appSnapshot, query) { appSnapshot.filter { it.label.contains(query, true) } }
    Column(modifier.width(480.dp).heightIn(max = maxHeight).shadow(25.dp, RoundedCornerShape(9.dp)).clip(RoundedCornerShape(9.dp)).background(Color(0xF12A2B31)).border(1.dp, Color(0x775E6068), RoundedCornerShape(9.dp)).padding(19.dp)) {
        Row(Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF1C1D22)).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Search, null, tint = SecondaryText, modifier = Modifier.size(16.dp))
            BasicTextField(query, { query = it }, Modifier.weight(1f).padding(start = 8.dp), singleLine = true,
                textStyle = TextStyle(color = PrimaryText, fontSize = 11.sp), decorationBox = { inner -> if (query.isEmpty()) Text("Digite aqui para pesquisar", color = SecondaryText, fontSize = 11.sp); inner() })
        }
        Spacer(Modifier.height(15.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (query.isEmpty()) "Aplicativos" else "Resultados", color = PrimaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f)); Text("Todos  ›", color = SecondaryText, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(columns = GridCells.Adaptive(67.dp), modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 220.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (query.isEmpty()) {
                item { StartTile("Explorador", "folder", onOpenExplorer) }
                item { StartTile("Microsoft Edge", "edge", onOpenBrowser) }
                item { StartTile("Configurações", "settings", onOpenSettings) }
            }
            items(visible, key = { it.packageName }) { app ->
                var expanded by remember(app.packageName) { mutableStateOf(false) }
                Box {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).combinedClickable(onClick = { onLaunch(app) }, onLongClick = { expanded = true }).padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(DrawableToBitmap.toBitmapCompat(app.icon).asImageBitmap(), app.label, Modifier.size(28.dp))
                        Text(app.label, color = PrimaryText, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    DropdownMenu(expanded, { expanded = false }) {
                        DropdownMenuItem(text = { Text(if (app.packageName in pinned) "Desafixar da área de trabalho" else "Fixar na área de trabalho") }, onClick = { if (app.packageName in pinned) onUnpin(app) else onPin(app); expanded = false })
                        DropdownMenuItem(text = { Text("Abrir") }, onClick = { onLaunch(app); expanded = false })
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp)); Divider(color = Color(0x335E6068))
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Person, null, tint = Color(0xFFD0D3DB), modifier = Modifier.size(24.dp))
            Column(Modifier.padding(start = 8.dp)) { Text("Este PC", color = PrimaryText, fontSize = 10.sp); Text("Conta local", color = SecondaryText, fontSize = 8.sp) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onLock, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Filled.Lock, "Bloquear WinDesk", tint = SecondaryText, modifier = Modifier.size(17.dp))
            }
            Icon(Icons.Filled.PowerSettingsNew, null, tint = SecondaryText, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun StartTile(label: String, kind: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).combinedClickable(onClick = onClick).padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        when (kind) {
            "folder" -> Icon(Icons.Filled.Folder, null, tint = Color(0xFFFFD15C), modifier = Modifier.size(29.dp))
            "settings" -> Icon(Icons.Filled.Settings, null, tint = Color(0xFFB8C5D6), modifier = Modifier.size(28.dp))
            else -> Text("e", color = Color(0xFF28C7B7), fontWeight = FontWeight.Bold, fontSize = 27.sp)
        }
        Text(label, color = PrimaryText, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun WindowsTaskbar(
    clock: String, date: String, startOpen: Boolean, windows: List<DesktopWindow>,
    onStart: () -> Unit, onExplorer: () -> Unit, onBrowser: () -> Unit, onSettings: () -> Unit,
    onQuick: () -> Unit, onLock: () -> Unit, onWindow: (Long) -> Unit, modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxWidth().height(48.dp).background(Color(0xE91E2028)).border(1.dp, Color(0x334B4D55))) {
        Row(Modifier.align(Alignment.Center).height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(5.dp)).background(if (startOpen) Color(0x443B92D8) else Color.Transparent).combinedClickable(onClick = onStart), contentAlignment = Alignment.Center) { WinLogo() }
            Row(Modifier.padding(start = 8.dp).width(145.dp).height(31.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF34353C)).combinedClickable(onClick = onStart).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, null, tint = SecondaryText, modifier = Modifier.size(15.dp)); Text("Pesquisar", color = SecondaryText, fontSize = 10.sp, modifier = Modifier.padding(start = 6.dp))
            }
            TaskbarButton(Icons.Filled.Folder, "Explorador", Color(0xFFFFD15C), onExplorer)
            TaskbarButton(null, "Edge", Color(0xFF28C7B7), onBrowser)
            TaskbarButton(Icons.Filled.Settings, "Configurações", Color(0xFFB7C8DC), onSettings)
            windows.takeLast(3).forEach { w ->
                Box(Modifier.padding(start = 3.dp).height(31.dp).widthIn(min = 35.dp, max = 95.dp).clip(RoundedCornerShape(4.dp)).background(if (w.minimized) Color.Transparent else Color(0x554A4B54)).combinedClickable(onClick = { onWindow(w.id) }).padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
                    Text(w.title, color = PrimaryText, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Row(Modifier.align(Alignment.CenterEnd).padding(end = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Wifi, null, tint = PrimaryText, modifier = Modifier.size(14.dp))
            Icon(Icons.Filled.Tune, null, tint = PrimaryText, modifier = Modifier.padding(start = 6.dp).size(14.dp))
            Column(Modifier.padding(horizontal = 8.dp), horizontalAlignment = Alignment.End) {
                Text(clock, color = PrimaryText, fontSize = 9.sp); Text(date, color = SecondaryText, fontSize = 8.sp)
            }
            IconButton(onClick = onLock, modifier = Modifier.size(27.dp)) { Icon(Icons.Filled.Lock, "Bloquear WinDesk", tint = PrimaryText, modifier = Modifier.size(14.dp)) }
            IconButton(onClick = onQuick, modifier = Modifier.size(29.dp)) { Icon(Icons.Filled.MoreHoriz, "Configurações rápidas", tint = PrimaryText, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
private fun TaskbarButton(icon: androidx.compose.ui.graphics.vector.ImageVector?, label: String, tint: Color, onClick: () -> Unit) {
    Box(Modifier.padding(start = 2.dp).size(35.dp).clip(RoundedCornerShape(5.dp)).combinedClickable(onClick = onClick), contentAlignment = Alignment.Center) {
        if (icon != null) Icon(icon, label, tint = tint, modifier = Modifier.size(20.dp)) else Text("e", color = tint, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WindowsQuickPanel(modifier: Modifier = Modifier, onSettings: () -> Unit, onLock: () -> Unit) {
    Column(modifier.width(285.dp).shadow(18.dp, RoundedCornerShape(10.dp)).clip(RoundedCornerShape(10.dp)).background(Color(0xF12B2C32)).padding(15.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Wi-Fi", "Bluetooth", "Modo avião", "Economia").forEachIndexed { i, label ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(if (i < 2) Color(0xFF126BC0) else Color(0xFF42434A)).padding(8.dp)) {
                    Text(listOf("◉", "ᛒ", "✈", "◐")[i], color = Color.White, fontSize = 15.sp)
                    Text(label, color = Color.White, fontSize = 8.sp, maxLines = 1)
                }
            }
        }
        Button(onClick = onSettings, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF404149))) { Text("Abrir Configurações", fontSize = 10.sp) }
        Button(onClick = onLock, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF126BC0))) { Text("Bloquear WinDesk", fontSize = 10.sp) }
    }
}

@Composable
private fun WindowsExplorer(storageGranted: Boolean, refreshSignal: Int, onRequestStorage: () -> Unit) {
    val context = LocalContext.current
    val root = remember { Environment.getExternalStorageDirectory() }
    var current by remember { mutableStateOf(root) }
    var search by remember { mutableStateOf("") }
    var refresh by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<File?>(null) }
    var dialog by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(refreshSignal, storageGranted) { refresh++ }
    val entries: List<StorageEntry> = remember(current, refresh, storageGranted, search) {
        if (!storageGranted || !current.exists() || !current.isDirectory) emptyList() else {
            runCatching<List<StorageEntry>> {
                current.listFiles()?.filter { !it.isHidden && (search.isBlank() || it.name.contains(search, true)) }
                    ?.map { StorageEntry(it, it.isDirectory, it.length(), it.lastModified()) }
                    ?.sortedWith(compareBy<StorageEntry>({ !it.directory }, { it.file.name.lowercase(Locale.ROOT) })) ?: emptyList()
            }.getOrDefault(emptyList())
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(43.dp).background(Color(0xFF25262B)).padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { current.parentFile?.let { current = it; search = "" } }, enabled = current != root, modifier = Modifier.size(30.dp)) { Icon(Icons.Filled.ArrowBack, "Voltar", tint = SecondaryText, modifier = Modifier.size(16.dp)) }
            IconButton(onClick = { current = root; search = "" }, modifier = Modifier.size(30.dp)) { Icon(Icons.Filled.Home, "Início", tint = SecondaryText, modifier = Modifier.size(16.dp)) }
            IconButton(onClick = { refresh++ }, modifier = Modifier.size(30.dp)) { Icon(Icons.Filled.Refresh, "Atualizar", tint = SecondaryText, modifier = Modifier.size(16.dp)) }
            Text("Este PC  ›  ${current.relativeToOrNull(root)?.path?.replace(File.separator, "  ›  ")?.ifBlank { "Armazenamento interno" } ?: "Armazenamento interno"}", color = PrimaryText, fontSize = 10.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            BasicTextField(search, { search = it }, Modifier.width(135.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF17181C)).padding(horizontal = 8.dp, vertical = 7.dp), singleLine = true, textStyle = TextStyle(color = PrimaryText, fontSize = 10.sp), decorationBox = { inner -> if (search.isEmpty()) Text("Pesquisar", color = SecondaryText, fontSize = 10.sp); inner() })
        }
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.width(145.dp).fillMaxHeight().background(Color(0xFF202126)).padding(8.dp)) {
                ExplorerNav("Acesso rápido", "⌂") { current = root; search = "" }
                ExplorerNav("Área de Trabalho", "▣") { navigateKnown(root, "Desktop") { current = it; refresh++ } }
                ExplorerNav("Downloads", "⬇") { navigateKnown(root, "Download") { current = it; refresh++ } }
                ExplorerNav("Documentos", "▤") { navigateKnown(root, "Documents") { current = it; refresh++ } }
                ExplorerNav("Imagens", "▧") { navigateKnown(root, "Pictures") { current = it; refresh++ } }
                ExplorerNav("Músicas", "♫") { navigateKnown(root, "Music") { current = it; refresh++ } }
                ExplorerNav("Vídeos", "▣") { navigateKnown(root, "Movies") { current = it; refresh++ } }
                Divider(Modifier.padding(vertical = 7.dp), color = Color(0x335C5D62))
                ExplorerNav("Este PC", "▰") { current = root; search = "" }
                ExplorerNav("Armazenamento (C:)", "▰") { current = root; search = "" }
            }
            Column(Modifier.weight(1f).fillMaxHeight().padding(12.dp)) {
                if (!storageGranted) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Storage, null, tint = Color(0xFF75B9F5), modifier = Modifier.size(44.dp))
                        Text("Acesse o armazenamento do telefone", color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                        Text("Para mostrar pastas e arquivos como no Explorador do Windows, o Android precisa autorizar o acesso a todos os arquivos.", color = SecondaryText, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 340.dp).padding(top = 6.dp))
                        Button(onClick = onRequestStorage, modifier = Modifier.padding(top = 15.dp)) { Text("Permitir acesso ao armazenamento", fontSize = 10.sp) }
                    }
                } else if (current == root) {
                    Text("Dispositivos e unidades", color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                    val stat = runCatching { StatFs(root.absolutePath) }.getOrNull()
                    val total = stat?.totalBytes ?: 0L
                    val free = stat?.availableBytes ?: 0L
                    val used = (total - free).coerceAtLeast(0)
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color(0xFF24252A)).combinedClickable(onClick = { current = root }).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Storage, null, tint = Color(0xFFB8C9DB), modifier = Modifier.size(36.dp))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("Armazenamento interno (C:)", color = PrimaryText, fontSize = 12.sp)
                            Text("${formatBytes(free)} livres de ${formatBytes(total)}", color = SecondaryText, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp))
                            Box(Modifier.fillMaxWidth().padding(top = 8.dp).height(7.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF44454B))) {
                                Box(Modifier.fillMaxWidth(if (total > 0) used.toFloat() / total else 0f).height(7.dp).background(Color(0xFF2787D8)))
                            }
                        }
                    }
                    Text("Pastas do telefone", color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
                    Text("Algumas pastas protegidas pelo Android, como Android/data e Android/obb, continuam bloqueadas pelo sistema.", color = SecondaryText, fontSize = 8.sp, modifier = Modifier.padding(bottom = 6.dp))
                    LazyVerticalGrid(columns = GridCells.Adaptive(100.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(entries, key = { it.file.absolutePath }) { e -> FileTile(e, onClick = { if (e.directory) current = e.file else openFile(context, e.file) }) }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(current.name.ifBlank { "Armazenamento interno" }, color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text("${entries.size} itens", color = SecondaryText, fontSize = 9.sp)
                    }
                    if (entries.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Esta pasta está vazia.", color = SecondaryText, fontSize = 11.sp) }
                    } else {
                        LazyVerticalGrid(columns = GridCells.Adaptive(100.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 8.dp)) {
                            items(entries, key = { it.file.absolutePath }) { e ->
                                var menu by remember(e.file.absolutePath) { mutableStateOf(false) }
                                Box {
                                    FileTile(e, onClick = { if (e.directory) current = e.file else openFile(context, e.file) }, onLongClick = { selected = e.file; menu = true })
                                    DropdownMenu(menu, { menu = false }) {
                                        DropdownMenuItem(text = { Text("Abrir") }, onClick = { if (e.directory) current = e.file else openFile(context, e.file); menu = false })
                                        DropdownMenuItem(text = { Text("Compartilhar") }, onClick = { shareFile(context, e.file); menu = false })
                                        DropdownMenuItem(text = { Text("Renomear") }, onClick = { nameInput = e.file.name; dialog = "rename"; menu = false })
                                        DropdownMenuItem(text = { Text("Excluir") }, onClick = { selected = e.file; dialog = "delete"; menu = false })
                                    }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        TextButton(onClick = { nameInput = "Nova pasta"; dialog = "newfolder" }) { Text("+ Nova pasta", fontSize = 9.sp) }
                        TextButton(onClick = { current = root; search = "" }) { Text("Este PC", fontSize = 9.sp) }
                    }
                }
                message?.let { Text(it, color = SecondaryText, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp)) }
            }
        }
    }

    if (dialog == "newfolder" || dialog == "rename") {
        AlertDialog(onDismissRequest = { dialog = "" }, containerColor = Color(0xFF303138), title = { Text(if (dialog == "newfolder") "Criar pasta" else "Renomear", color = PrimaryText) },
            text = { OutlinedTextField(nameInput, { nameInput = it }, singleLine = true, label = { Text("Nome") }) },
            confirmButton = { TextButton(onClick = {
                val target = if (dialog == "newfolder") File(current, nameInput.trim()) else selected?.let { File(it.parentFile, nameInput.trim()) }
                val safeName = nameInput.trim().let { it.isNotBlank() && it != "." && it != ".." && !it.contains("/") && !it.contains("\\") }
                val ok = target != null && safeName && if (dialog == "newfolder") target.mkdir() else selected?.renameTo(target) == true
                message = if (ok) "Operação concluída." else "Não foi possível concluir. Verifique o nome e as permissões."
                refresh++; dialog = ""
            }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = { dialog = "" }) { Text("Cancelar") } })
    } else if (dialog == "delete") {
        AlertDialog(onDismissRequest = { dialog = "" }, containerColor = Color(0xFF303138), title = { Text("Excluir item?", color = PrimaryText) }, text = { Text("${selected?.name} será removido do armazenamento.", color = SecondaryText) },
            confirmButton = { TextButton(onClick = { val ok = selected?.deleteRecursively() == true; message = if (ok) "Item excluído." else "Não foi possível excluir."; refresh++; dialog = "" }) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = { dialog = "" }) { Text("Cancelar") } })
    }
}

private fun navigateKnown(root: File, folder: String, onNavigate: (File) -> Unit) {
    val dest = File(root, folder)
    if (dest.exists() && dest.isDirectory) onNavigate(dest)
}

@Composable
private fun ExplorerNav(label: String, glyph: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).combinedClickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(glyph, color = Color(0xFFB9CDE3), fontSize = 13.sp, modifier = Modifier.width(19.dp))
        Text(label, color = SecondaryText, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FileTile(entry: StorageEntry, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(vertical = 8.dp, horizontal = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(if (entry.directory) Icons.Filled.Folder else Icons.Filled.Description, null, tint = if (entry.directory) Color(0xFFFFCE57) else Color(0xFFC7D7EA), modifier = Modifier.size(34.dp))
        Text(entry.file.name, color = PrimaryText, fontSize = 9.sp, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble(); var i = 0
    while (value >= 1024 && i < units.lastIndex) { value /= 1024; i++ }
    return String.format(Locale.getDefault(), "%.1f %s", value, units[i])
}

private fun openFile(context: Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val ext = file.extension.lowercase(Locale.ROOT)
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(intent, "Abrir com"))
    } catch (_: Exception) { Toast.makeText(context, "Nenhum aplicativo compatível foi encontrado para este arquivo.", Toast.LENGTH_SHORT).show() }
}

private fun shareFile(context: Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).setType("*/*").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, "Compartilhar arquivo"))
    } catch (_: Exception) { Toast.makeText(context, "Não foi possível compartilhar este arquivo.", Toast.LENGTH_SHORT).show() }
}

@Composable
private fun EdgeBrowser() {
    var address by remember { mutableStateOf("https://www.bing.com") }
    var current by remember { mutableStateOf("https://www.bing.com") }
    var web by remember { mutableStateOf<WebView?>(null) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(39.dp).background(Color(0xFF27282D)).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { web?.goBack() }, modifier = Modifier.size(29.dp)) { Icon(Icons.Filled.ArrowBack, null, tint = SecondaryText, modifier = Modifier.size(15.dp)) }
            IconButton(onClick = { web?.goForward() }, modifier = Modifier.size(29.dp)) { Icon(Icons.Filled.ArrowForward, null, tint = SecondaryText, modifier = Modifier.size(15.dp)) }
            IconButton(onClick = { web?.reload() }, modifier = Modifier.size(29.dp)) { Icon(Icons.Filled.Refresh, null, tint = SecondaryText, modifier = Modifier.size(15.dp)) }
            BasicTextField(address, { address = it }, Modifier.weight(1f).clip(RoundedCornerShape(15.dp)).background(Color(0xFF191A1F)).padding(horizontal = 10.dp, vertical = 7.dp), singleLine = true, textStyle = TextStyle(color = PrimaryText, fontSize = 10.sp))
            TextButton(onClick = { val target = when { address.startsWith("http://") || address.startsWith("https://") -> address; address.contains(".") && !address.contains(" ") -> "https://$address"; else -> "https://www.bing.com/search?q=" + Uri.encode(address) }; current = target; web?.loadUrl(target) }) { Text("Ir", fontSize = 9.sp) }
        }
        AndroidView(
            factory = { ctx -> WebView(ctx).apply {
            settings.javaScriptEnabled = true; settings.domStorageEnabled = true; settings.safeBrowsingEnabled = true
            webViewClient = object : WebViewClient() { override fun onPageFinished(view: WebView?, url: String?) { if (!url.isNullOrBlank()) { current = url; address = url } } }
            webChromeClient = WebChromeClient(); loadUrl(current); web = this
        } },
            modifier = Modifier.fillMaxSize(),
            update = { web = it }
        )
    }
}

@Composable
private fun WindowsSettings(
    page: String, onPage: (String) -> Unit,
    autoFloating: Boolean, onAutoFloating: (Boolean) -> Unit,
    storageGranted: Boolean, onStorage: () -> Unit, onHomeLauncher: () -> Unit,
    lockScreenEnabled: Boolean, onLockScreenEnabled: (Boolean) -> Unit, onPreviewLock: () -> Unit
) {
    val context = LocalContext.current
    val pages = listOf("Sistema", "Bluetooth e dispositivos", "Personalizar", "Aplicativos", "Multitarefa", "Tela de bloqueio", "Contas", "Hora e idioma", "Privacidade e segurança")
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.width(185.dp).fillMaxHeight().background(Color(0xFF202126)).padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
                Icon(Icons.Filled.Settings, null, tint = Color(0xFFB6C8DB), modifier = Modifier.size(18.dp))
                Text("Configurações", color = PrimaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 7.dp))
            }
            Row(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF17181C)).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, null, tint = SecondaryText, modifier = Modifier.size(14.dp)); Text("Buscar uma configuração", color = SecondaryText, fontSize = 8.sp, modifier = Modifier.padding(start = 5.dp))
            }
            Spacer(Modifier.height(9.dp))
            pages.forEach { p -> Row(Modifier.fillMaxWidth().padding(vertical = 1.dp).clip(RoundedCornerShape(4.dp)).background(if (p == page) Color(0xFF303943) else Color.Transparent).combinedClickable(onClick = { onPage(p) }).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (p == page) "▮" else "•", color = if (p == page) WindowsBlue else SecondaryText, fontSize = 12.sp, modifier = Modifier.width(17.dp)); Text(p, color = if (p == page) PrimaryText else SecondaryText, fontSize = 9.sp)
            } }
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 17.dp)) {
            Text(page, color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("Configurações do WinDesk", color = SecondaryText, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp, bottom = 13.dp))
            when (page) {
                "Sistema" -> {
                    SettingCard("Tela", "Área de trabalho horizontal")
                    SettingCard("Armazenamento", if (storageGranted) "Acesso ao armazenamento autorizado" else "O Explorador precisa de autorização")
                    SettingAction("Permitir acesso aos arquivos", "Autorizar o Explorador a mostrar o armazenamento compartilhado do telefone", "Gerenciar") { onStorage() }
                    SettingAction("Substituir a tela inicial do celular", "Escolher WinDesk como aplicativo HOME padrão do Android", "Escolher") { onHomeLauncher() }
                    SettingCard("Sobre", "WinDesk para Android • versão 0.4.0")
                }
                "Tela de bloqueio" -> {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color(0xFF292A30)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Tela de bloqueio estilo Windows", color = PrimaryText, fontSize = 10.sp)
                            Text("Mostra relógio, data, papel de parede e botão de entrada do WinDesk.", color = SecondaryText, fontSize = 8.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        Switch(checked = lockScreenEnabled, onCheckedChange = onLockScreenEnabled)
                    }
                    SettingCard("Proteção do Android", "O PIN, padrão, senha e biometria são verificados pela janela segura do Android. O WinDesk nunca recebe esses dados.")
                    SettingAction("Pré-visualizar e bloquear", "Abrir a tela de bloqueio do WinDesk e solicitar autenticação do POCO X7", "Bloquear") { onPreviewLock() }
                    SettingCard("Importante", "Este bloqueio protege a sessão do WinDesk. A tela de bloqueio do celular continua sendo controlada pelo Android e aparece normalmente ao pressionar o botão liga/desliga.")
                }
                "Multitarefa" -> {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color(0xFF292A30)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) { Text("Tentar abrir aplicativos em janelas", color = PrimaryText, fontSize = 10.sp); Text("Solicita ao HyperOS/Android a abertura com limites menores. O sistema pode ignorar o pedido.", color = SecondaryText, fontSize = 8.sp, modifier = Modifier.padding(top = 4.dp)) }
                        Switch(autoFloating, onAutoFloating)
                    }
                    SettingCard("Compatibilidade", "Ative Forçar atividades redimensionáveis nas Opções do desenvolvedor do POCO X7.")
                    SettingCard("Fallback", "Quando o sistema não aceitar, o app abre normalmente.")
                }
                "Personalizar" -> { SettingCard("Papel de parede", "Fundo azul inspirado no Windows 11"); SettingCard("Ícones", "Estilo de ícones e controles Windows"); SettingCard("Barra de tarefas", "Menu Iniciar centralizado e aplicativos fixados") }
                "Aplicativos" -> { SettingCard("Aplicativos instalados", "Mostrados no menu Iniciar e podem ser fixados na área de trabalho"); SettingCard("Aplicativos internos", "Explorador de Arquivos, Microsoft Edge e Configurações") }
                "Bluetooth e dispositivos" -> SettingAction("Dispositivos conectados", "Abrir as configurações de conexão do Android", "Abrir") { try { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) } catch (_: Exception) { } }
                "Contas" -> SettingCard("Este PC", "Conta local do WinDesk")
                "Hora e idioma" -> SettingCard("Data e hora", "Usa o relógio e idioma configurados no Android")
                else -> { SettingCard("Privacidade", "O acesso ao armazenamento é controlado por permissão especial do Android"); SettingCard("Acesso a arquivos", if (storageGranted) "Autorizado" else "Não autorizado") }
            }
        }
    }
}

@Composable
private fun SettingCard(title: String, description: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 7.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF292A30)).padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
        Column { Text(title, color = PrimaryText, fontSize = 10.sp, fontWeight = FontWeight.Medium); Text(description, color = SecondaryText, fontSize = 8.sp, modifier = Modifier.padding(top = 4.dp)) }
    }
}

@Composable
private fun SettingAction(title: String, description: String, button: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 7.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF292A30)).padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) { Text(title, color = PrimaryText, fontSize = 10.sp); Text(description, color = SecondaryText, fontSize = 8.sp, modifier = Modifier.padding(top = 4.dp)) }
        TextButton(onClick = onClick) { Text(button, fontSize = 9.sp) }
    }
}

@Composable
private fun RecycleBin() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.Delete, null, tint = Color(0xFFB9CADC), modifier = Modifier.size(45.dp)); Text("A Lixeira está vazia", color = PrimaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
    } }
}
