package com.commitpulse.app.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.commitpulse.app.data.DayCommit
import com.commitpulse.app.data.commitsWord
import com.commitpulse.app.data.lastCompleteWeek
import com.commitpulse.app.data.tr
import com.commitpulse.app.data.weeklyDigestText
import com.commitpulse.app.ui.MainActivity
import java.time.LocalDate

object NotificationHelper {
    const val CHANNEL_DIGEST = "weekly_digest"
    const val CHANNEL_ALERTS = "activity_alerts"

    private const val NOTIF_ID_DIGEST = 1001
    private const val NOTIF_ID_STREAK = 1002
    private const val NOTIF_ID_GOAL = 1003
    private const val NOTIF_ID_MILESTONE = 1004
    private const val NOTIF_ID_PERSONAL_BEST = 1005

    /** Kamienie milowe serii, dla których warto pogratulować. */
    val STREAK_MILESTONES = listOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_DIGEST, tr("Podsumowanie tygodnia", "Weekly summary"), NotificationManager.IMPORTANCE_DEFAULT),
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ALERTS, tr("Alerty aktywności", "Activity alerts"), NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    private fun contentIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun showWeeklyDigest(context: Context, history: List<DayCommit>) {
        val digest = weeklyDigestText(lastCompleteWeek(history, LocalDate.now()))
        val text = "${digest.headline}\n${digest.comparison}"

        val notification = NotificationCompat.Builder(context, CHANNEL_DIGEST)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(tr("Commit Pulse — podsumowanie tygodnia", "Commit Pulse — weekly summary"))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(contentIntent(context))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notifyIfPermitted(NOTIF_ID_DIGEST, notification)
    }

    fun showStreakAtRisk(context: Context) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(tr("Seria zagrożona 🔥", "Streak at risk 🔥"))
            .setContentText(tr("Dziś jeszcze brak kontrybucji — nie przerywaj serii.", "No contributions yet today — keep the streak going."))
            .setContentIntent(contentIntent(context))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notifyIfPermitted(NOTIF_ID_STREAK, notification)
    }

    /** Motywujące powiadomienie przy przekroczeniu kolejnego kamienia milowego serii commitów. */
    fun showStreakMilestone(context: Context, streakDays: Int) {
        val body = when {
            streakDays < 14 -> tr(
                "Rozkręcasz się! $streakDays dni z rzędu — złap tempo i jedź dalej.",
                "You’re getting going! $streakDays days in a row — find your pace and carry on.",
            )
            streakDays < 50 -> tr(
                "$streakDays dni bez przerwy. To już nawyk, nie przypadek — świetna robota.",
                "$streakDays days without a break. That’s a habit, not luck — great work.",
            )
            else -> tr(
                "$streakDays dni serii! Niewielu tu dociera — to naprawdę imponujący wynik.",
                "A $streakDays-day streak! Few get this far — that’s truly impressive.",
            )
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(tr("Seria $streakDays dni! 🔥", "$streakDays-day streak! 🔥"))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent(context))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notifyIfPermitted(NOTIF_ID_MILESTONE, notification)
    }

    /** Motywujące powiadomienie, gdy dzisiejsza liczba commitów pobije dotychczasowy rekord. */
    fun showPersonalBest(context: Context, count: Int) {
        val text = tr(
            "Nowy rekord dnia: $count ${commitsWord(count)}. Najlepszy wynik w historii tego widgetu!",
            "New daily record: $count ${commitsWord(count)}. The best result this widget has seen!",
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(tr("Nowy rekord dnia 🚀", "New daily record 🚀"))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(contentIntent(context))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notifyIfPermitted(NOTIF_ID_PERSONAL_BEST, notification)
    }

    fun showGoalReached(context: Context, goal: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(tr("Cel dzienny osiągnięty 🎯", "Daily goal reached 🎯"))
            .setContentText(tr("Masz już $goal ${commitsWord(goal)} dzisiaj. Świetna robota!", "You already have $goal ${commitsWord(goal)} today. Great work!"))
            .setContentIntent(contentIntent(context))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notifyIfPermitted(NOTIF_ID_GOAL, notification)
    }

    private fun NotificationManagerCompat.notifyIfPermitted(id: Int, notification: android.app.Notification) {
        if (areNotificationsEnabled()) {
            try {
                notify(id, notification)
            } catch (_: SecurityException) {
                // Brak uprawnienia POST_NOTIFICATIONS — po prostu pomijamy powiadomienie.
            }
        }
    }
}
