package com.commitpulse.app

import android.app.Application
import android.content.res.Configuration
import androidx.glance.appwidget.updateAll
import com.commitpulse.app.data.AppLanguage
import com.commitpulse.app.github.GitHubRepository
import com.commitpulse.app.settings.SettingsRepository
import com.commitpulse.app.widget.CommitPulseWidget
import com.commitpulse.app.work.NotificationHelper
import com.commitpulse.app.work.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class CommitPulseApp : Application() {
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val gitHubRepository: GitHubRepository by lazy { GitHubRepository(this) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        AppLanguage.refresh(this)
        NotificationHelper.ensureChannels(this)
        appScope.launch {
            WorkScheduler.scheduleAll(applicationContext, settingsRepository.currentSettings())
        }
        followLanguage()
    }

    /** Zmiana języka telefonu albo aplikacji od razu dotyczy też widgetu i nazw powiadomień. */
    private fun followLanguage() {
        appScope.launch {
            AppLanguage.polish.drop(1).collect {
                NotificationHelper.ensureChannels(this@CommitPulseApp)
                runCatching { CommitPulseWidget().updateAll(this@CommitPulseApp) }
            }
        }
    }

    /** Zmiana tapety/motywu zmienia kolory Material You — przerysuj widget z nowymi kolorami. */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        AppLanguage.refresh(this)
        appScope.launch { CommitPulseWidget().updateAll(applicationContext) }
    }
}

fun android.content.Context.commitPulseApp(): CommitPulseApp =
    applicationContext as CommitPulseApp
