package com.sharukh.jarvis.commands

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.provider.Settings
import com.sharukh.jarvis.data.AssistantLanguage
import java.text.DateFormat
import java.util.Date

data class LaunchableApp(val label: String, val packageName: String)

sealed interface PhoneAction {
    data object ChooseApp : PhoneAction
    data class SetFlashlight(val enabled: Boolean) : PhoneAction
    data class SetLanguage(val language: AssistantLanguage) : PhoneAction
}

data class CommandResult(
    val response: String,
    val action: PhoneAction? = null
)

class PhoneCommandHandler(private val context: Context) {
    fun handle(input: String): CommandResult? {
        val command = input.trim().lowercase()
        return when {
            command.contains("speak in hindi") || command.contains("switch to hindi") ->
                CommandResult(
                    "बिल्कुल Sharukh. अब मैं हिंदी में बात करूँगा।",
                    PhoneAction.SetLanguage(AssistantLanguage.HINDI)
                )

            command.contains("speak in telugu") || command.contains("switch to telugu") ->
                CommandResult(
                    "తప్పకుండా Sharukh. ఇకపై నేను తెలుగులో మాట్లాడతాను.",
                    PhoneAction.SetLanguage(AssistantLanguage.TELUGU)
                )

            command.contains("speak in english") || command.contains("switch to english") ->
                CommandResult(
                    "Of course, Sharukh. I'll speak in English.",
                    PhoneAction.SetLanguage(AssistantLanguage.ENGLISH)
                )

            command in setOf("hello jarvis", "hi jarvis", "hello", "hi") ->
                CommandResult("Hello Sharukh. All systems are ready.")

            "what can you do" in command ->
                CommandResult(
                    "I can answer questions through your configured AI service, help with " +
                        "learning, open supported apps, and tell you the date, time or battery status."
                )

            command.contains("what") && command.contains("date") ->
                CommandResult("Today is ${DateFormat.getDateInstance(DateFormat.FULL).format(Date())}.")

            command.contains("what") && command.contains("time") ->
                CommandResult("The current time is ${DateFormat.getTimeInstance().format(Date())}.")

            command.contains("battery") ->
                batteryStatus()

            command.contains("flashlight") || command.contains("torch") ->
                flashlightCommand(command)

            command.contains("phone settings") || command == "open settings" ->
                launchSettings()

            command.contains("calculator") ->
                launchCalculator()

            command.contains("youtube") ->
                openYoutube()

            command.contains("chrome") ->
                openChrome()

            command.contains("google") ->
                openGoogle()

            command == "open apps" || command == "show installed apps" ||
                command == "open installed apps" ->
                CommandResult("Choose an installed app to open.", PhoneAction.ChooseApp)

            command.startsWith("open ") ->
                openInstalledApp(input.trim().substringAfter("open ", "").trim())

            else -> null
        }
    }

    fun installedApps(): List<LaunchableApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return context.packageManager.queryIntentActivities(launcherIntent, 0)
            .mapNotNull { resolved ->
                val info = resolved.activityInfo.applicationInfo
                val label = context.packageManager.getApplicationLabel(info).toString()
                if (info.packageName == context.packageName) null
                else LaunchableApp(label, info.packageName)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(app: LaunchableApp): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
            ?: return false
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun batteryStatus(): CommandResult {
        val manager = context.getSystemService(BatteryManager::class.java)
        val level = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val status = when (
            manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS)
        ) {
            BatteryManager.BATTERY_STATUS_CHARGING,
            BatteryManager.BATTERY_STATUS_FULL -> "and charging"
            else -> "and not charging"
        }
        return if (level in 0..100) {
            CommandResult("Your battery is at $level% $status.")
        } else {
            CommandResult("I couldn't read the battery level on this device.")
        }
    }

    private fun flashlightCommand(command: String): CommandResult? {
        val enabled = when {
            command.contains("turn on") || command.contains("switch on") -> true
            command.contains("turn off") || command.contains("switch off") -> false
            else -> return CommandResult("Say “turn flashlight on” or “turn flashlight off”.")
        }
        return CommandResult(
            "Please confirm turning the flashlight ${if (enabled) "on" else "off"}.",
            PhoneAction.SetFlashlight(enabled)
        )
    }

    private fun launchSettings(): CommandResult = startActivity(
        Intent(Settings.ACTION_SETTINGS),
        "Opening phone settings."
    )

    private fun launchCalculator(): CommandResult {
        val calculator = installedApps().firstOrNull {
            it.label.contains("calculator", ignoreCase = true) ||
                it.label.contains("calc", ignoreCase = true)
        }
        return if (calculator != null && launchApp(calculator)) {
            CommandResult("Opening ${calculator.label}.")
        } else {
            CommandResult("I couldn't find a calculator app on this phone.")
        }
    }

    private fun openYoutube(): CommandResult {
        val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")
            ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
        return startActivity(intent, "Opening YouTube.")
    }

    private fun openChrome(): CommandResult {
        val intent = context.packageManager.getLaunchIntentForPackage("com.android.chrome")
        return if (intent == null) {
            CommandResult("Chrome isn't installed on this phone.")
        } else {
            startActivity(intent, "Opening Chrome.")
        }
    }

    private fun openGoogle(): CommandResult =
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")), "Opening Google.")

    private fun openInstalledApp(requestedName: String): CommandResult {
        val app = installedApps().firstOrNull {
            it.label.equals(requestedName, ignoreCase = true)
        } ?: installedApps().firstOrNull {
            it.label.contains(requestedName, ignoreCase = true)
        }
        return if (app != null && launchApp(app)) {
            CommandResult("Opening ${app.label}.")
        } else {
            CommandResult("I couldn't find an installed app named “$requestedName”.")
        }
    }

    private fun startActivity(intent: Intent, successMessage: String): CommandResult =
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            CommandResult(successMessage)
        } catch (_: android.content.ActivityNotFoundException) {
            CommandResult("That action isn't available on this phone.")
        } catch (_: SecurityException) {
            CommandResult("Android blocked that action.")
        }
}
