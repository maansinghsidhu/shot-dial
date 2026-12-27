package com.northfield.shotdial.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.BuildConfig
import com.northfield.shotdial.R
import com.northfield.shotdial.domain.model.BillingMessage
import com.northfield.shotdial.domain.model.BillingPlan
import com.northfield.shotdial.domain.model.EntitlementState
import com.northfield.shotdial.ui.components.StudioOverlaySheet

@Composable
fun ProStudioSheet(
    entitlement: EntitlementState,
    onSelectPlan: (BillingPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onTogglePreviewPro: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    StudioOverlaySheet(onDismiss = onDismiss) {
        ProSheetHeader()
        Spacer(modifier = Modifier.height(14.dp))
        ProHighlightsList()
        PendingAndStatusNotices(entitlement = entitlement)
        Spacer(modifier = Modifier.height(14.dp))
        BillingPlan.entries.forEach { plan ->
            PlanOptionCard(plan = plan, entitlement = entitlement, onSelectPlan = onSelectPlan)
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onRestorePurchases,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("btn_restore_purchases"),
        ) {
            Text(stringResource(R.string.pro_restore_btn))
        }
        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(12.dp))
            ProPreviewSwitchCard(
                checked = entitlement.isPreviewProEnabled,
                onCheckedChange = onTogglePreviewPro,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.End).defaultMinSize(minHeight = 48.dp).testTag("btn_close_pro"),
        ) {
            Text(stringResource(R.string.pro_close_btn))
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProSheetHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Outlined.WorkspacePremium,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.pro_sheet_title), style = MaterialTheme.typography.headlineSmall)
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.pro_sheet_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ProHighlightsList() {
    val highlights = listOf(
        stringResource(R.string.pro_highlight_ocr),
        stringResource(R.string.pro_highlight_cloud),
        stringResource(R.string.pro_highlight_pdf),
        stringResource(R.string.pro_highlight_analytics),
    )
    highlights.forEach { bullet ->
        Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = bullet, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun PendingAndStatusNotices(entitlement: EntitlementState) {
    if (entitlement.isPendingPurchase) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.pro_pending_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
    val messageRes = when (entitlement.message) {
        BillingMessage.PLAY_UNAVAILABLE -> R.string.pro_msg_play_unavailable
        BillingMessage.PURCHASE_CANCELED -> R.string.pro_msg_canceled
        BillingMessage.RESTORE_COMPLETED -> R.string.pro_msg_restored
        BillingMessage.NO_PURCHASES_FOUND -> R.string.pro_msg_none_found
        BillingMessage.BILLING_ERROR -> R.string.pro_msg_error
        else -> null
    }
    if (messageRes != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun PlanOptionCard(
    plan: BillingPlan,
    entitlement: EntitlementState,
    onSelectPlan: (BillingPlan) -> Unit,
) {
    val isBestValue = plan == BillingPlan.YEARLY
    val price = entitlement.productPrices[plan.productId] ?: plan.fallbackPrice
    val bg = if (isBestValue) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val border = if (isBestValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

    Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(width = if (isBestValue) 2.dp else 1.dp, color = border),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        when (plan) {
                            BillingPlan.MONTHLY -> R.string.pro_plan_monthly
                            BillingPlan.YEARLY -> R.string.pro_plan_yearly
                            BillingPlan.LIFETIME -> R.string.pro_plan_lifetime
                        },
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(text = price, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Button(
                onClick = { onSelectPlan(plan) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_buy_${plan.name.lowercase()}"),
            ) {
                Text(stringResource(if (entitlement.hasPurchasedPro) R.string.pro_btn_active else R.string.pro_btn_select))
            }
        }
    }
}

@Composable
private fun ProPreviewSwitchCard(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val toggleState = if (checked) ToggleableState.On else ToggleableState.Off
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Switch
                toggleableState = toggleState
            }
            .clickable { onCheckedChange(!checked) }
            .testTag("switch_pro_preview"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.pro_preview_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    text = stringResource(R.string.pro_preview_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
            )
        }
    }
}
