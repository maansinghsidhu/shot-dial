package com.northfield.shotdial.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.BuildConfig
import com.northfield.shotdial.R
import com.northfield.shotdial.data.prefs.ThemeMode
import com.northfield.shotdial.data.sync.CloudSyncStatus
import com.northfield.shotdial.ui.ShotDialUiState
import com.northfield.shotdial.ui.components.StudioOverlaySheet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSyncSheet(
    uiState: ShotDialUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetAutoHaptics: (Boolean) -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = uiState.preferences

    StudioOverlaySheet(onDismiss = onDismiss) {
        Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(14.dp))
        CloudVaultSyncCard(
            sync = uiState.cloudSync,
            onGoogleSignIn = onGoogleSignIn,
            onSignOut = onSignOut,
            onSyncNow = onSyncNow,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.settings_appearance_header),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = prefs.themeMode == mode,
                    onClick = { onSetThemeMode(mode) },
                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        ToggleSettingRow(
            title = stringResource(R.string.settings_dynamic_title),
            subtitle = stringResource(R.string.settings_dynamic_subtitle),
            checked = prefs.useDynamicColor,
            onCheckedChange = onSetDynamicColor,
        )
        ToggleSettingRow(
            title = stringResource(R.string.settings_haptics_title),
            subtitle = stringResource(R.string.settings_haptics_subtitle),
            checked = prefs.autoHapticsEnabled,
            onCheckedChange = onSetAutoHaptics,
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = {
                val url = "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial"
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
        ) {
            Text(stringResource(R.string.settings_privacy_policy))
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.End).defaultMinSize(minHeight = 48.dp),
        ) {
            Text(stringResource(R.string.settings_done_btn))
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudVaultSyncCard(
    sync: CloudSyncStatus,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    Text(
        text = stringResource(R.string.settings_cloud_header),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = sync.signedInEmail?.let { stringResource(R.string.settings_signed_in_fmt, it) }
                    ?: stringResource(R.string.settings_offline_mode),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "Tenant: ${BuildConfig.FIREBASE_TENANT_ID} · DB: ${BuildConfig.FIRESTORE_DATABASE_ID}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            sync.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (sync.signedInUid == null) {
                    Button(
                        onClick = onGoogleSignIn,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_google_signin"),
                    ) {
                        Text(stringResource(R.string.settings_sign_in_google))
                    }
                } else {
                    Button(
                        onClick = onSyncNow,
                        enabled = !sync.isSyncing,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_sync_cloud"),
                    ) {
                        val syncRes = if (sync.isSyncing) R.string.settings_syncing else R.string.settings_sync_now
                        Text(stringResource(syncRes))
                    }
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Text(stringResource(R.string.settings_sign_out))
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
