package com.northfield.shotdial.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.shotdial.domain.model.BillingMessage
import com.northfield.shotdial.domain.model.BillingPlan
import com.northfield.shotdial.domain.model.EntitlementState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProStudioSheet(
    entitlement: EntitlementState,
    onSelectPlan: (BillingPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onTogglePreviewPro: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ShotDial Pro Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Unlock AI Bag Label Scanning (Gemini 2.5), Multi-Device Cloud Vault Sync, Cafe SOP PDFs, and the 6-Grinder Comparison Matrix.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))

            val highlights = listOf(
                "AI Coffee-Bag Label OCR & Origin/Grind Extractor",
                "Multi-Device Cloud Vault via Tenant Auth & Firestore",
                "Shareable Cafe-Grade PDF Dial-In SOP Sheets",
                "Unlimited Bean Archive & Historical EY% Trend Charts",
            )
            highlights.forEach { bullet ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = bullet, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (entitlement.isPendingPurchase) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Your Google Play purchase is pending confirmation. Pro unlocks automatically once confirmed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            val messageText = when (entitlement.message) {
                BillingMessage.PLAY_UNAVAILABLE -> "Google Play Billing is unavailable on this device/build."
                BillingMessage.PURCHASE_CANCELED -> "Purchase canceled."
                BillingMessage.RESTORE_COMPLETED -> "Pro entitlement restored."
                BillingMessage.NO_PURCHASES_FOUND -> "No active ShotDial Pro purchases found."
                BillingMessage.BILLING_ERROR -> "Unable to process Play Billing request."
                else -> null
            }
            if (messageText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = messageText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            BillingPlan.entries.forEach { plan ->
                val isBestValue = plan == BillingPlan.YEARLY
                val price = entitlement.productPrices[plan.productId] ?: plan.fallbackPrice
                Surface(
                    color = if (isBestValue) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isBestValue) 2.dp else 1.dp,
                        color = if (isBestValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (plan) {
                                    BillingPlan.MONTHLY -> "Monthly Studio"
                                    BillingPlan.YEARLY -> "Annual Studio · BEST VALUE"
                                    BillingPlan.LIFETIME -> "Lifetime Roaster Unlock"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = price,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Button(
                            onClick = { onSelectPlan(plan) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_buy_${plan.name.lowercase()}"),
                        ) {
                            Text(if (entitlement.hasPurchasedPro) "Active" else "Select")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text("Restore Google Play Purchases")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Offline / QA Preview Switch for testing Free vs Pro tiers without Play Store network
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offline Pro Preview Mode",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Preview Pro tools locally when offline or testing",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = entitlement.isPreviewProEnabled,
                        onCheckedChange = onTogglePreviewPro,
                        modifier = Modifier.testTag("switch_pro_preview"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End).defaultMinSize(minHeight = 48.dp),
            ) {
                Text("Close")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
