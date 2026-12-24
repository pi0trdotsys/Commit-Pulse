package com.commitpulse.app.ui.screens

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commitpulse.app.data.AppLanguage
import com.commitpulse.app.data.tr
import com.commitpulse.app.github.GitHubAccount
import com.commitpulse.app.github.GitHubErrors
import com.commitpulse.app.ui.components.Chip
import com.commitpulse.app.ui.components.ChipRow
import com.commitpulse.app.ui.components.Section
import com.commitpulse.app.ui.StudioBadge
import com.commitpulse.app.update.UpdateCard
import com.commitpulse.app.update.UpdateTexts

@Composable
fun AccountScreen(
    account: GitHubAccount?,
    isSyncing: Boolean,
    lastError: String?,
    onSignIn: (String) -> Unit,
    onSignOut: () -> Unit,
) {
    val polish by AppLanguage.polish.collectAsState()
    var token by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Section(
            title = tr("Konto GitHub", "GitHub account"),
            hint = tr("Realne pobieranie aktywności przez GitHub GraphQL API.", "Your real activity, read from the GitHub GraphQL API."),
        ) {
            Card {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (account != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountCircle, null, modifier = Modifier.size(40.dp))
                            Column(modifier = Modifier.padding(start = 12.dp)) {
                                Text(account.login, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(tr("Połączono", "Connected"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }
                        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                            Text(tr("Wyloguj", "Sign out"))
                        }
                    } else {
                        Text(
                            tr(
                                "Wklej Personal Access Token (classic), scope: read:user. Token jest szyfrowany i zapisywany tylko lokalnie na urządzeniu.",
                                "Paste a personal access token (classic) with the read:user scope. It is encrypted and stored only on this phone.",
                            ),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                        OutlinedTextField(
                            value = token,
                            onValueChange = { token = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("ghp_••••••••••••••••") },
                            visualTransformation = PasswordVisualTransformation(),
                        )
                        Button(
                            onClick = { onSignIn(token) },
                            enabled = !isSyncing && token.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text(tr("Połącz z GitHub", "Connect to GitHub"))
                            }
                        }
                        if (lastError != null && lastError.isNotBlank()) {
                            Text(GitHubErrors.inCurrentLanguage(lastError), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        Section(
            title = tr("Źródła aktywności", "Activity sources"),
            hint = tr(
                "GitHub GraphQL zwraca łączną liczbę kontrybucji (commity, PR-y, review'y, issue) dla właściciela tokenu — bez podziału per typ w rozbiciu dziennym.",
                "GitHub gives one number of contributions a day for the owner of the token (commits, PRs, reviews and issues together), not split by type.",
            ),
        ) {
            Card {
                Column {
                    listOf(
                        tr("Commity publiczne", "Public commits") to true,
                        tr("Commity prywatne", "Private commits") to true,
                        tr("Pull requesty", "Pull requests") to false,
                        tr("Review'y", "Reviews") to false,
                    )
                        .forEach { (label, defaultChecked) ->
                            var checked by remember { mutableStateOf(defaultChecked) }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(label, fontSize = 14.sp)
                                Switch(checked = checked, onCheckedChange = { checked = it })
                            }
                        }
                }
            }
        }

        LanguageSection()

        Card { UpdateCard(Modifier.padding(20.dp), remember(polish) { UpdateTexts(polish) }) }

        StudioBadge()
    }
}

/** Zmiana działa od razu, także w widgecie i powiadomieniach. */
@Composable
private fun LanguageSection() {
    val context = LocalContext.current
    var chosen by remember { mutableStateOf(AppLanguage.chosen(context)) }

    Section(
        title = tr("Język", "Language"),
        hint = tr("Dotyczy aplikacji, widgetu i powiadomień.", "For the app, the widget and the notifications."),
    ) {
        ChipRow {
            listOf(null to tr("Jak w systemie", "System default"), "pl" to "Polski", "en" to "English").forEach { (tag, label) ->
                Chip(
                    active = chosen == tag,
                    onClick = {
                        if (chosen != tag) {
                            chosen = tag
                            AppLanguage.choose(context, tag)
                            // Od Androida 13 ekran odświeża sam system.
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) (context as? Activity)?.recreate()
                        }
                    },
                    label = label,
                )
            }
        }
    }
}
