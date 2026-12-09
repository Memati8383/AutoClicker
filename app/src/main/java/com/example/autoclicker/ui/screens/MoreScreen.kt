package com.example.autoclicker.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.AutoClickerViewModel
import com.example.autoclicker.Lang
import com.example.autoclicker.ui.icons.AppIcons
import com.example.autoclicker.ui.components.AppCard
import com.example.autoclicker.ui.components.AppChip
import com.example.autoclicker.ui.components.BrandMark
import com.example.autoclicker.ui.components.ExpandableCard
import com.example.autoclicker.ui.components.Hairline
import com.example.autoclicker.ui.components.IconBubble
import com.example.autoclicker.ui.components.ScreenHeading
import com.example.autoclicker.ui.components.SectionLabel
import com.example.autoclicker.ui.theme.LocalExtraColors

@Composable
fun MoreScreen(
    vm: AutoClickerViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extras = LocalExtraColors.current
    val dark = AutoClickerViewModel._isDarkTheme.value

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeading(
            title = Lang.get("more_title"),
            subtitle = Lang.get("more_subtitle"),
        )

        /* ── Help ─────────────────────────────────────────── */
        ExpandableCard(
            title = Lang.get("help_title"),
            icon = AppIcons.help,
            subtitle = Lang.get("help_subtitle"),
            initiallyExpanded = true,
        ) {
            HelpStep(
                number = "1",
                title = Lang.get("help_step1"),
                description = Lang.get("help_step1_desc"),
            )
            HelpStep(
                number = "2",
                title = Lang.get("help_step2"),
                description = Lang.get("help_step2_desc"),
            )
            HelpStep(
                number = "3",
                title = Lang.get("help_step3"),
                description = Lang.get("help_step3_desc"),
                last = true,
            )
            Spacer(Modifier.height(14.dp))
            Hairline()
            Spacer(Modifier.height(14.dp))
            Text(
                text = Lang.get("help_usage"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            UsageRow(Lang.get("help_single"), Lang.get("help_single_desc"))
            Spacer(Modifier.height(8.dp))
            UsageRow(Lang.get("help_multi"), Lang.get("help_multi_desc"))
            Spacer(Modifier.height(8.dp))
            UsageRow(Lang.get("help_stop"), Lang.get("help_stop_desc"))
        }

        /* ── Feedback ─────────────────────────────────────── */
        ExpandableCard(
            title = Lang.get("feedback"),
            icon = AppIcons.feedback,
            subtitle = Lang.get("feedback_subtitle"),
        ) {
            FeedbackForm()
        }

        /* ── About ────────────────────────────────────────── */
        ExpandableCard(
            title = Lang.get("about"),
            icon = AppIcons.info,
            subtitle = Lang.get("about_subtitle"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(size = 52.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = Lang.get("app_name"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = Lang.get("about_version"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = Lang.get("about_desc"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 21.sp,
            )
            Spacer(Modifier.height(16.dp))
            Hairline()
            Spacer(Modifier.height(12.dp))
            SectionLabel(Lang.get("about_links"))
            Spacer(Modifier.height(10.dp))
            LinkRow(
                icon = AppIcons.instagram,
                label = "Instagram",
                url = "https://instagram.com/ferit22901",
            )
            LinkRow(
                icon = AppIcons.code,
                label = "GitHub",
                url = "https://github.com/Memati8383",
            )
            LinkRow(
                icon = AppIcons.mail,
                label = Lang.get("email"),
                url = "mailto:akdemirferit608@gmail.com",
            )
            LinkRow(
                icon = AppIcons.folder,
                label = Lang.get("source_code"),
                url = "https://github.com/Memati8383/AutoClicker",
                last = true,
            )
        }

        /* ── Preferences & actions ────────────────────────── */
        AppCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
            ActionRow(
                icon = if (dark) AppIcons.sun else AppIcons.moon,
                title = Lang.get("theme"),
                subtitle = if (dark) Lang.get("theme_dark") else Lang.get("theme_light"),
                onClick = { AutoClickerViewModel.toggleTheme(context) },
            )
            Hairline(Modifier.padding(horizontal = 18.dp))
            ActionRow(
                icon = AppIcons.globe,
                title = Lang.get("language"),
                subtitle = if (Lang.current == "tr") "Türkçe" else "English",
                onClick = { AutoClickerViewModel.toggleLang(context) },
            )
            Hairline(Modifier.padding(horizontal = 18.dp))
            ActionRow(
                icon = AppIcons.share,
                title = Lang.get("share"),
                subtitle = Lang.get("share_subtitle"),
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, Lang.get("share_text"))
                    }
                    context.startActivity(Intent.createChooser(send, Lang.get("share")))
                },
            )
            Hairline(Modifier.padding(horizontal = 18.dp))
            ActionRow(
                icon = AppIcons.logout,
                title = Lang.get("exit"),
                subtitle = Lang.get("exit_subtitle"),
                onClick = { (context as? Activity)?.finish() },
                danger = true,
            )
        }

        Text(
            text = "Auto Clicker · ${Lang.get("about_version")}",
            style = MaterialTheme.typography.bodySmall,
            color = extras.faint,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Help                                                        */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun HelpStep(
    number: String,
    title: String,
    description: String,
    last: Boolean = false,
) {
    Row {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            if (!last) {
                Box(
                    Modifier
                        .width(1.dp)
                        .height(42.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.padding(top = 3.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, end = 4.dp),
            )
        }
    }
}

@Composable
private fun UsageRow(title: String, description: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .padding(top = 6.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Feedback                                                    */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun FeedbackForm() {
    val context = LocalContext.current
    var type by remember { mutableStateOf("feedback_idea") }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val canSend = subject.isNotBlank() && description.isNotBlank()

    val types = listOf(
        "feedback_bug" to Lang.get("feedback_bug"),
        "feedback_idea" to Lang.get("feedback_idea"),
        "feedback_opinion" to Lang.get("feedback_opinion"),
    )

    Column {
        SectionLabel(Lang.get("feedback_type"))
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            types.forEach { (id, label) ->
                AppChip(
                    label = label,
                    selected = type == id,
                    onClick = { type = id },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it.take(80) },
            label = { Text(Lang.get("feedback_subject")) },
            placeholder = { Text(Lang.get("feedback_subject_hint")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = feedbackColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it.take(1200) },
            label = { Text(Lang.get("feedback_desc")) },
            placeholder = { Text(Lang.get("feedback_desc_hint")) },
            minLines = 4,
            shape = RoundedCornerShape(14.dp),
            colors = feedbackColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(14.dp))
        Surface(
            onClick = {
                val body = buildString {
                    appendLine("${Lang.get("feedback_type")}: ${Lang.get(type)}")
                    appendLine("${Lang.get("feedback_subject")}: $subject")
                    appendLine()
                    appendLine(description)
                }
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:akdemirferit608@gmail.com")
                    putExtra(Intent.EXTRA_SUBJECT, "[${Lang.get(type)}] $subject")
                    putExtra(Intent.EXTRA_TEXT, body)
                }
                runCatching { context.startActivity(intent) }
            },
            enabled = canSend,
            shape = RoundedCornerShape(14.dp),
            color = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painter = AppIcons.send, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(Lang.get("feedback_send"), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun feedbackColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.20f),
)

/* ─────────────────────────────────────────────────────────── */
/*  Rows                                                        */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun LinkRow(
    icon: Painter,
    label: String,
    url: String,
    last: Boolean = false,
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                val intent = if (url.startsWith("mailto:")) {
                    Intent(Intent.ACTION_SENDTO).apply { data = Uri.parse(url) }
                } else {
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(intent) }
            }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painter = AppIcons.chevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
    if (!last) {
        Hairline(Modifier.padding(start = 31.dp))
    }
}

@Composable
private fun ActionRow(
    icon: Painter,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    danger: Boolean = false,
) {
    val tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val bg = if (danger) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBubble(icon = icon, size = 38.dp, tint = tint, background = bg)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
        Icon(
            painter = AppIcons.chevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}
