package com.sharukh.jarvis.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sharukh.jarvis.BuildConfig
import com.sharukh.jarvis.ai.AiClient
import com.sharukh.jarvis.commands.LaunchableApp
import com.sharukh.jarvis.commands.PhoneAction
import com.sharukh.jarvis.commands.PhoneCommandHandler
import com.sharukh.jarvis.data.AppSettings
import com.sharukh.jarvis.data.AssistantLanguage
import com.sharukh.jarvis.data.ChatMessage
import com.sharukh.jarvis.data.SettingsRepository
import com.sharukh.jarvis.ui.theme.JarvisTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private val ElectricBlue = Color(0xFF35B8FF)
private val Cyan = Color(0xFF57E5F5)
private val MutedText = Color(0xFF9BAABD)

@Composable
fun JarvisApp(settingsRepository: SettingsRepository) {
    val settings by settingsRepository.settings.collectAsState(initial = AppSettings())
    JarvisTheme(darkTheme = settings.darkTheme) {
        JarvisShell(settingsRepository, settings)
    }
}

@Composable
private fun JarvisShell(repository: SettingsRepository, settings: AppSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val commandHandler = remember(context) { PhoneCommandHandler(context) }
    val aiClient = remember { AiClient() }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var historyLoaded by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var retryPrompt by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var listening by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    var showApps by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf(emptyList<LaunchableApp>()) }
    var pendingFlashlight by remember { mutableStateOf<Boolean?>(null) }
    var flashlightDialog by remember { mutableStateOf(false) }
    var online by remember { mutableStateOf(false) }
    var welcomeVisible by remember { mutableStateOf(false) }

    val textToSpeech = remember { mutableStateOf<TextToSpeech?>(null) }
    val recognizer = remember { mutableStateOf<SpeechRecognizer?>(null) }
    val currentSettings by rememberUpdatedState(settings)
    val startRecognition by rememberUpdatedState(newValue = {
        val service = recognizer.value
        if (service != null && SpeechRecognizer.isRecognitionAvailable(context)) {
            listening = true
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, settings.language.localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS")
            }
            service.startListening(intent)
        } else {
            scope.launch { snackbar.showSnackbar("Speech recognition isn't available on this device.") }
        }
    })

    val microphonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecognition()
        else scope.launch { snackbar.showSnackbar("Microphone permission is needed for voice input.") }
    }
    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val enabled = pendingFlashlight
        pendingFlashlight = null
        if (granted && enabled != null) {
            setFlashlight(context, enabled) { message ->
                scope.launch { snackbar.showSnackbar(message) }
            }
        } else if (!granted) {
            scope.launch { snackbar.showSnackbar("Camera permission is needed to control the flashlight.") }
        }
    }

    LaunchedEffect(Unit) {
        val saved = settingsRepository.settings.firstSettings()
        if (saved.saveHistory) {
            messages.addAll(SettingsRepository.decodeConversation(saved.conversationJson))
        }
        if (messages.isEmpty()) {
            messages.add(
                ChatMessage("assistant", "Hello Sharukh. JARVIS is online. How can I assist you today?")
            )
        }
        historyLoaded = true
        welcomeVisible = true
    }
    LaunchedEffect(messages.toList(), settings.saveHistory, historyLoaded) {
        if (historyLoaded && settings.saveHistory) repository.saveConversation(messages.toList())
    }
    LaunchedEffect(settings.voiceOutput, settings.speechRate, settings.speechVolume, settings.language) {
        textToSpeech.value?.let { engine ->
            engine.setSpeechRate(settings.speechRate)
            engine.setLanguage(Locale.forLanguageTag(settings.language.localeTag))
        }
    }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.value?.language = Locale.forLanguageTag(settings.language.localeTag)
            }
        }
        textToSpeech.value = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            textToSpeech.value = null
        }
    }
    DisposableEffect(context) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onDispose { }
        } else {
            val service = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer.value = service
            service.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() { listening = false }
                override fun onError(error: Int) {
                    listening = false
                    scope.launch {
                        snackbar.showSnackbar(
                            when (error) {
                                SpeechRecognizer.ERROR_NO_MATCH -> "I didn't catch that. Please try again."
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                                SpeechRecognizer.ERROR_NETWORK,
                                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech recognition needs an internet connection."
                                else -> "Speech recognition stopped. Please try again."
                            }
                        )
                    }
                }
                override fun onResults(results: Bundle?) {
                    listening = false
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (spoken.isNotBlank()) {
                        input = spoken
                        submitMessage(
                            spoken,
                            currentSettings,
                            messages,
                            commandHandler,
                            aiClient,
                            scope,
                            snackbar,
                            onLoading = { loading = it },
                            onError = { errorMessage = it },
                            onRetryPrompt = { retryPrompt = it },
                            onApps = {
                                apps = commandHandler.installedApps()
                                showApps = true
                            },
                            onFlashlight = {
                                pendingFlashlight = it
                                flashlightDialog = true
                            },
                            onLanguage = {
                                scope.launch { settingsRepository.updateLanguage(it) }
                            },
                            onSpeak = { text, language ->
                                speak(text, currentSettings.copy(language = language), textToSpeech.value) {
                                    speaking = it
                                }
                            }
                        )
                        input = ""
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            onDispose {
                service.destroy()
                recognizer.value = null
            }
        }
    }
    DisposableEffect(context) {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { online = true }
            override fun onLost(network: Network) { online = hasValidatedNetwork(manager) }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                online = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        }
        online = hasValidatedNetwork(manager)
        manager.registerNetworkCallback(NetworkRequest.Builder().build(), callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }

    val onRetry = {
        val prompt = retryPrompt
        if (prompt != null) {
            retryPrompt = null
            requestAiResponse(
                prompt, settings, messages, aiClient, scope, snackbar,
                onLoading = { loading = it },
                onError = { errorMessage = it },
                onRetryPrompt = { retryPrompt = it },
                onSpeak = { text, language ->
                    speak(text, settings.copy(language = language), textToSpeech.value) {
                        speaking = it
                    }
                }
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        if (page) {
            SettingsScreen(
                settings = settings,
                repository = repository,
                snackbar = snackbar,
                onBack = { page = false }
            )
        } else {
            HomeScreen(
                messages = messages,
                input = input,
                onInputChange = { input = it },
                loading = loading,
                errorMessage = errorMessage,
                retryAvailable = retryPrompt != null,
                online = online,
                listening = listening,
                speaking = speaking,
                welcomeVisible = welcomeVisible,
                onSettings = { page = true },
                onClear = {
                    messages.clear()
                    messages.add(
                        ChatMessage("assistant", "Hello Sharukh. JARVIS is online. How can I assist you today?")
                    )
                    errorMessage = null
                    retryPrompt = null
                    scope.launch { repository.clearConversation() }
                },
                onSend = {
                    val prompt = input.trim()
                    if (prompt.isNotEmpty() && !loading) {
                        input = ""
                        submitMessage(
                            prompt, settings, messages, commandHandler, aiClient, scope, snackbar,
                            onLoading = { loading = it },
                            onError = { errorMessage = it },
                            onRetryPrompt = { retryPrompt = it },
                            onApps = {
                                apps = commandHandler.installedApps()
                                showApps = true
                            },
                            onFlashlight = {
                                pendingFlashlight = it
                                flashlightDialog = true
                            },
                            onLanguage = {
                                scope.launch { repository.updateLanguage(it) }
                            },
                            onSpeak = { text, language ->
                                speak(text, settings.copy(language = language), textToSpeech.value) {
                                    speaking = it
                                }
                            }
                        )
                    }
                },
                onMicrophone = {
                    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                        scope.launch { snackbar.showSnackbar("Speech recognition isn't available on this device.") }
                    } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        startRecognition()
                    } else {
                        microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onStopSpeaking = {
                    textToSpeech.value?.stop()
                    speaking = false
                },
                onReplay = {
                    messages.lastOrNull { it.role == "assistant" }?.text?.let {
                        speak(it, settings, textToSpeech.value) { speaking = it }
                    }
                },
                onRetry = onRetry,
                onCopy = { text ->
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("JARVIS response", text))
                    scope.launch { snackbar.showSnackbar("Response copied to clipboard.") }
                },
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (showApps) {
        AlertDialog(
            onDismissRequest = { showApps = false },
            title = { Text("Installed apps") },
            text = {
                LazyColumn {
                    itemsIndexed(apps) { _, app ->
                        Text(
                            text = app.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showApps = false
                                    if (!commandHandler.launchApp(app)) {
                                        scope.launch { snackbar.showSnackbar("Couldn't open ${app.label}.") }
                                    }
                                }
                                .padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showApps = false }) { Text("Close") }
            }
        )
    }

    if (flashlightDialog && pendingFlashlight != null) {
        val requestedState = pendingFlashlight!!
        AlertDialog(
            onDismissRequest = {
                flashlightDialog = false
                pendingFlashlight = null
            },
            title = { Text("Confirm flashlight") },
            text = { Text("Allow JARVIS to turn the flashlight ${if (requestedState) "on" else "off"}?") },
            confirmButton = {
                TextButton(onClick = {
                    flashlightDialog = false
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        setFlashlight(context, requestedState) { message ->
                            scope.launch { snackbar.showSnackbar(message) }
                        }
                        pendingFlashlight = null
                    } else {
                        cameraPermission.launch(Manifest.permission.CAMERA)
                    }
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = {
                    flashlightDialog = false
                    pendingFlashlight = null
                }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HomeScreen(
    messages: List<ChatMessage>,
    input: String,
    onInputChange: (String) -> Unit,
    loading: Boolean,
    errorMessage: String?,
    retryAvailable: Boolean,
    online: Boolean,
    listening: Boolean,
    speaking: Boolean,
    welcomeVisible: Boolean,
    onSettings: () -> Unit,
    onClear: () -> Unit,
    onSend: () -> Unit,
    onMicrophone: () -> Unit,
    onStopSpeaking: () -> Unit,
    onReplay: () -> Unit,
    onRetry: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                        accent.copy(alpha = 0.035f)
                    )
                )
            )
            .padding(WindowInsets.statusBars.asPaddingValues())
            .padding(horizontal = 18.dp)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("JARVIS", fontSize = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text(" AI", color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            StatusPill(label = "JARVIS ONLINE", color = Cyan)
            IconButton(onClick = onSettings) {
                Text("⚙", color = MaterialTheme.colorScheme.onSurface, fontSize = 22.sp)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                AnimatedVisibility(visible = welcomeVisible) {
                    Text(
                        "Hello, SHARUKH.",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    if (listening) "Listening for your voice…" else "Your personal assistant is ready.",
                    color = MutedText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
            CoreOrb(active = listening || loading || speaking, modifier = Modifier.size(118.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onMicrophone,
                colors = ButtonDefaults.buttonColors(containerColor = if (listening) Color(0xFFB63D52) else accent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(if (listening) "●  Listening…" else "🎙  Voice assistant", fontWeight = FontWeight.SemiBold)
            }
            IconButton(
                onClick = onClear,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.10f))
            ) {
                Text("＋", color = Cyan, fontSize = 24.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 1.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("CONVERSATION", color = MutedText, fontSize = 10.sp, letterSpacing = 1.7.sp)
            Spacer(Modifier.weight(1f))
            Text(
                if (online) "● ONLINE" else "● OFFLINE",
                color = if (online) Cyan else Color(0xFFFFB46A),
                fontSize = 10.sp
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Clear",
                color = accent,
                fontSize = 12.sp,
                modifier = Modifier.clickable(onClick = onClear).padding(5.dp)
            )
        }
        Divider(color = accent.copy(alpha = 0.16f))

        val conversationListState = rememberLazyListState()
        LaunchedEffect(messages.size, loading, errorMessage) {
            val lastIndex = conversationListState.layoutInfo.totalItemsCount - 1
            if (lastIndex >= 0) conversationListState.animateScrollToItem(lastIndex)
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            reverseLayout = false,
            state = conversationListState
        ) {
            itemsIndexed(messages) { _, message ->
                MessageBubble(message = message, onCopy = onCopy)
            }
            if (loading) {
                item {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("JARVIS is thinking…", color = MutedText, fontSize = 13.sp)
                    }
                }
            }
            if (errorMessage != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF44232B))
                            .padding(12.dp)
                    ) {
                        Text(errorMessage, color = Color(0xFFFFC5CC), fontSize = 13.sp)
                        if (retryAvailable) {
                            TextButton(onClick = onRetry) { Text("Retry", color = Cyan) }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onReplay) { Text("↻ Replay", fontSize = 12.sp) }
            if (speaking) TextButton(onClick = onStopSpeaking) { Text("■ Stop speaking", fontSize = 12.sp) }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 8.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(start = 16.dp, end = 7.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f).padding(vertical = 9.dp),
                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send
                ),
                singleLine = false,
                decorationBox = { inner ->
                    Box {
                        if (input.isEmpty()) {
                            Text("Message JARVIS…", color = MutedText, fontSize = 15.sp)
                        }
                        inner()
                    }
                }
            )
            Button(
                onClick = onSend,
                enabled = !loading && input.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text("Send")
            }
        }
    }
}

@Composable
private fun CoreOrb(active: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "jarvis-core")
    val pulse by transition.animateFloat(
        initialValue = 0.91f,
        targetValue = if (active) 1.09f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 650 else 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core-pulse"
    )
    Canvas(modifier = modifier.scale(pulse)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.39f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Cyan.copy(alpha = 0.4f), ElectricBlue.copy(alpha = 0.14f), Color.Transparent),
                center = center,
                radius = radius * 1.8f
            ),
            radius = radius * 1.8f,
            center = center
        )
        drawCircle(
            brush = Brush.linearGradient(listOf(ElectricBlue, Color(0xFF07192C), Cyan)),
            radius = radius * 0.75f,
            center = center
        )
        drawCircle(
            color = Cyan.copy(alpha = 0.85f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = ElectricBlue.copy(alpha = 0.7f),
            radius = radius * 1.23f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawLine(
            color = Cyan.copy(alpha = 0.7f),
            start = Offset(center.x - radius * 0.58f, center.y),
            end = Offset(center.x + radius * 0.58f, center.y),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Cyan.copy(alpha = 0.7f),
            start = Offset(center.x, center.y - radius * 0.58f),
            end = Offset(center.x, center.y + radius * 0.58f),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = center)
    }
}

@Composable
private fun StatusPill(label: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.32f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, color = color, fontSize = 9.sp, letterSpacing = 0.7.sp)
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, onCopy: (String) -> Unit) {
    val isUser = message.role == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isUser) ElectricBlue.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
                )
                .border(
                    1.dp,
                    if (isUser) ElectricBlue.copy(alpha = 0.24f) else Cyan.copy(alpha = 0.13f),
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 13.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isUser) "YOU" else "JARVIS",
                    color = if (isUser) ElectricBlue else Cyan,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(message.timestamp)),
                    color = MutedText,
                    fontSize = 9.sp
                )
            }
            Text(
                message.text,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            if (!isUser) {
                Text(
                    "Copy",
                    color = ElectricBlue,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.End).clickable { onCopy(message.text) }.padding(top = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: AppSettings,
    repository: SettingsRepository,
    snackbar: SnackbarHostState,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var endpoint by remember(settings.endpoint) { mutableStateOf(settings.endpoint) }
    var model by remember(settings.model) { mutableStateOf(settings.model) }
    var languageMenu by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(WindowInsets.statusBars.asPaddingValues())
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(58.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("‹  Back") }
            Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 26.dp)
        ) {
            item {
                SettingsSection(title = "AI PROVIDER") {
                    Text(
                        "Use your own HTTPS backend endpoint. Keep provider API keys on that server; " +
                            "JARVIS does not store or send API keys.",
                        color = MutedText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    SettingsTextField(
                        label = "Chat completions HTTPS URL",
                        value = endpoint,
                        onValueChange = { endpoint = it },
                        placeholder = "https://your-backend.example/v1/chat/completions"
                    )
                    SettingsTextField(
                        label = "Model name",
                        value = model,
                        onValueChange = { model = it },
                        placeholder = "Model configured on your backend"
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                repository.updateEndpoint(endpoint.trim())
                                repository.updateModel(model.trim())
                                snackbar.showSnackbar("AI backend settings saved.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save provider settings") }
                }
            }
            item {
                SettingsSection(title = "VOICE & LANGUAGE") {
                    Text("Assistant language", color = MutedText, fontSize = 12.sp)
                    Box {
                        Text(
                            "${settings.language.displayName}  ▾",
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { languageMenu = true }
                                .padding(14.dp)
                        )
                        DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                            AssistantLanguage.entries.forEach { language ->
                                DropdownMenuItem(
                                    text = { Text(language.displayName) },
                                    onClick = {
                                        languageMenu = false
                                        scope.launch { repository.updateLanguage(language) }
                                    }
                                )
                            }
                        }
                    }
                    SettingSwitch("Voice output", settings.voiceOutput) {
                        scope.launch { repository.updateVoiceOutput(it) }
                    }
                    Text("Speech speed  ${"%.1f".format(settings.speechRate)}×", color = MutedText, fontSize = 12.sp)
                    Slider(
                        value = settings.speechRate,
                        onValueChange = { scope.launch { repository.updateSpeechRate(it) } },
                        valueRange = 0.6f..1.5f
                    )
                    Text("Speech volume  ${(settings.speechVolume * 100).toInt()}%", color = MutedText, fontSize = 12.sp)
                    Slider(
                        value = settings.speechVolume,
                        onValueChange = { scope.launch { repository.updateSpeechVolume(it) } },
                        valueRange = 0f..1f
                    )
                }
            }
            item {
                SettingsSection(title = "APP PREFERENCES") {
                    SettingSwitch("Dark theme", settings.darkTheme) {
                        scope.launch { repository.updateDarkTheme(it) }
                    }
                    SettingSwitch("Save conversation history on this phone", settings.saveHistory) {
                        scope.launch { repository.updateSaveHistory(it) }
                    }
                    TextButton(
                        onClick = {
                            scope.launch {
                                repository.clearConversation()
                                snackbar.showSnackbar("Saved conversation cleared.")
                            }
                        }
                    ) { Text("Clear saved conversation") }
                }
            }
            item {
                SettingsSection(title = "ABOUT JARVIS") {
                    Text("JARVIS AI — Personal Assistant", fontWeight = FontWeight.SemiBold)
                    Text("Owner: SHARUKH", color = MutedText, fontSize = 13.sp)
                    Text("Version ${BuildConfig.VERSION_NAME}", color = MutedText, fontSize = 13.sp)
                    Text(
                        "AI replies require a configured backend. Phone actions run locally through supported Android APIs.",
                        color = MutedText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
            .border(1.dp, ElectricBlue.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = Cyan, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun SettingsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = MutedText, fontSize = 12.sp)
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun submitMessage(
    prompt: String,
    settings: AppSettings,
    messages: MutableList<ChatMessage>,
    commandHandler: PhoneCommandHandler,
    aiClient: AiClient,
    scope: kotlinx.coroutines.CoroutineScope,
    snackbar: SnackbarHostState,
    onLoading: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    onRetryPrompt: (String?) -> Unit,
    onApps: () -> Unit,
    onFlashlight: (Boolean) -> Unit,
    onLanguage: (AssistantLanguage) -> Unit,
    onSpeak: (String, AssistantLanguage) -> Unit
) {
    messages.add(ChatMessage("user", prompt))
    onError(null)
    onRetryPrompt(null)
    val command = commandHandler.handle(prompt)
    if (command != null) {
        messages.add(ChatMessage("assistant", command.response))
        when (val action = command.action) {
            PhoneAction.ChooseApp -> onApps()
            is PhoneAction.SetFlashlight -> onFlashlight(action.enabled)
            is PhoneAction.SetLanguage -> onLanguage(action.language)
            null -> Unit
        }
        val responseLanguage = (command.action as? PhoneAction.SetLanguage)?.language
            ?: settings.language
        onSpeak(command.response, responseLanguage)
    } else {
        requestAiResponse(
            prompt, settings, messages, aiClient, scope, snackbar,
            onLoading, onError, onRetryPrompt, onSpeak
        )
    }
}

private fun requestAiResponse(
    prompt: String,
    settings: AppSettings,
    messages: MutableList<ChatMessage>,
    aiClient: AiClient,
    scope: kotlinx.coroutines.CoroutineScope,
    snackbar: SnackbarHostState,
    onLoading: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    onRetryPrompt: (String?) -> Unit,
    onSpeak: (String, AssistantLanguage) -> Unit
) {
    onLoading(true)
    onError(null)
    scope.launch {
        try {
            val response = aiClient.reply(
                settings.endpoint,
                settings.model,
                messages.toList(),
                settings.language
            )
            messages.add(ChatMessage("assistant", response))
            onRetryPrompt(null)
            onSpeak(response, settings.language)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            val message = error.message ?: "Couldn't reach the AI backend. Check your connection and settings."
            onError(message)
            onRetryPrompt(prompt)
            snackbar.showSnackbar(message)
        } finally {
            onLoading(false)
        }
    }
}

private fun speak(
    text: String,
    settings: AppSettings,
    engine: TextToSpeech?,
    onSpeaking: (Boolean) -> Unit
) {
    if (!settings.voiceOutput || engine == null) return
    engine.language = Locale.forLanguageTag(settings.language.localeTag)
    engine.setSpeechRate(settings.speechRate)
    onSpeaking(true)
    engine.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) = Unit
        override fun onDone(utteranceId: String?) { onSpeaking(false) }
        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) { onSpeaking(false) }
    })
    val parameters = Bundle().apply {
        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.speechVolume)
    }
    engine.speak(
        text,
        TextToSpeech.QUEUE_FLUSH,
        parameters,
        "jarvis-${System.currentTimeMillis()}"
    )
}

private fun hasValidatedNetwork(manager: ConnectivityManager): Boolean {
    val network = manager.activeNetwork ?: return false
    val capabilities = manager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

private fun setFlashlight(context: Context, enabled: Boolean, onResult: (String) -> Unit) {
    val cameraManager = context.getSystemService(CameraManager::class.java)
    val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
        cameraManager.getCameraCharacteristics(id)
            .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    }
    if (cameraId == null) {
        onResult("This phone doesn't have a supported flashlight.")
        return
    }
    try {
        cameraManager.setTorchMode(cameraId, enabled)
        onResult("Flashlight turned ${if (enabled) "on" else "off"}.")
    } catch (_: Exception) {
        onResult("Android couldn't change the flashlight state.")
    }
}

private suspend fun kotlinx.coroutines.flow.Flow<AppSettings>.firstSettings(): AppSettings = first()
