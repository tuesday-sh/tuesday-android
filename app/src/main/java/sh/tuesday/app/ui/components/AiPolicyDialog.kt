package sh.tuesday.app.ui.components

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import sh.tuesday.app.theme.BrandPalette
import sh.tuesday.app.ui.uiAction
import sh.tuesday.app.ui.uiComponent
import sh.tuesday.app.ui.uiSlot

/**
 * Persists one-time acknowledgment of the AI Use & Data Privacy disclosure
 * shown on the user's first visit to Add Device.
 */
object AiPolicyStore {
    private const val PREFS_NAME = "tuesday_ai_policy_prefs"
    private const val KEY_ACKNOWLEDGED = "tuesday_ai_policy_acknowledged_v1"

    fun isAcknowledged(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ACKNOWLEDGED, false)
    }

    fun markAcknowledged(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ACKNOWLEDGED, true)
            .apply()
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ACKNOWLEDGED)
            .apply()
    }
}

/**
 * Centered AI Use & Data Privacy disclosure modal (single "OK" button).
 * Shown once on first visit to Add Device, and re-accessible anytime from
 * Settings -> Legal & Support -> AI Use & Data Privacy.
 */
@Composable
fun AiPolicyDialog(
    palette: BrandPalette,
    isStn: Boolean,
    requireExplicitOk: Boolean = true,
    onOpenPrivacyPolicy: () -> Unit,
    onAcknowledge: () -> Unit
) {
    val appName = if (isStn) "SureThingNet" else "Tuesday.sh"
    val okTextColor = if (isStn) Color.White else Color(0xFF0A0D10)

    Dialog(
        onDismissRequest = {
            if (!requireExplicitOk) onAcknowledge()
        },
        properties = DialogProperties(
            dismissOnBackPress = !requireExplicitOk,
            dismissOnClickOutside = !requireExplicitOk,
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(palette.bg)
                .border(1.dp, palette.borderStrong, RoundedCornerShape(18.dp))
                .padding(18.dp)
                .uiComponent("AiPolicyModal")
                .uiSlot("ai-policy-modal"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fixed header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "AI USE & DATA PRIVACY",
                    color = palette.accentText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "How $appName Uses AI",
                    color = palette.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 24.sp
                )
            }

            // Scrollable middle details (hugs content in portrait; scrolls in landscape)
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text(
                    text = "$appName offers optional AI-assisted hardware identification. By using photo or clue search, you agree to the following:",
                    color = palette.textMuted,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surface)
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    PolicyBulletRow(
                        palette = palette,
                        title = "Third-party AI partners:",
                        body = "Photos and optional device clues are sent via our server to Elastix.ai and Google Gemini to identify your hardware model."
                    )
                    HorizontalDivider(color = palette.border)
                    PolicyBulletRow(
                        palette = palette,
                        title = "What is sent:",
                        body = "Only the hardware photo(s) and clues you submit—never your name, email, location, or photo library."
                    )
                    HorizontalDivider(color = palette.border)
                    PolicyBulletRow(
                        palette = palette,
                        title = "Not stored or used for training:",
                        body = "Photos are processed in temporary memory only and deleted right away. Using AI is optional—Manual Entry and Barcode Scan are always available."
                    )
                }
            }

            // Fixed footer row with Privacy Policy link
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Review anytime in Settings.",
                    color = palette.textMuted,
                    fontSize = 12.sp
                )
                Text(
                    text = "Full Privacy Policy ↗",
                    color = palette.accentText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onOpenPrivacyPolicy() }
                        .uiAction("openPrivacyPolicy")
                )
            }

            // Single OK button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(palette.accent)
                    .clickable { onAcknowledge() }
                    .padding(vertical = 12.dp)
                    .uiAction("acknowledgeAiPolicy"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "OK",
                    color = okTextColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun PolicyBulletRow(
    palette: BrandPalette,
    title: String,
    body: String
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Bold)) {
                append("$title ")
            }
            withStyle(SpanStyle(color = palette.textMuted)) {
                append(body)
            }
        },
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
}
