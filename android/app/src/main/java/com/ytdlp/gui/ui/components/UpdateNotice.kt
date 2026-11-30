package com.ytdlp.gui.ui.components

import com.ytdlp.gui.util.t

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ytdlp.gui.util.AppUpdate
import com.ytdlp.gui.util.AppUpdateChecker
import kotlinx.coroutines.delay

/**
 * Aviso de versão nova do app. "Baixar" abre o APK no navegador; ao abrir o
 * arquivo baixado, o Android instala por cima (a assinatura é a mesma).
 * [showOffBadge] mostra, com os avisos desligados, um botão discreto para ligar.
 */
@Composable
fun UpdateNotice(showOffBadge: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var update by remember { mutableStateOf<AppUpdate?>(null) }
    var disabled by remember { mutableStateOf(AppUpdateChecker.isDisabled(context)) }
    var checkKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(checkKey) {
        delay(3000)
        update = AppUpdateChecker.check(context)
    }

    fun open(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) { /* sem navegador: nada a fazer */ }
    }

    update?.let { u ->
        Dialog(onDismissRequest = {
            AppUpdateChecker.skip(context, u.latest)
            update = null
        }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1E1E2E), Color(0xFF2D1B4E))))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFB24592).copy(alpha = 0.5f), Color(0xFF6B5CE7).copy(alpha = 0.5f))
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(t("android.update.title"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(10.dp))
                Text(
                    t("android.update.versions", "current" to u.current, "latest" to u.latest),
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                if (u.notes.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp)
                    ) {
                        Text(u.notes, fontSize = 13.sp, color = Color.White.copy(alpha = 0.75f), lineHeight = 19.sp)
                    }
                }

                Spacer(Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassOutlinedButton(
                        onClick = {
                            AppUpdateChecker.skip(context, u.latest)
                            update = null
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text(t("android.update.not_now")) }
                    GlassButton(
                        onClick = {
                            open(u.apkUrl.ifEmpty { u.pageUrl })
                            update = null
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (u.apkUrl.isNotEmpty()) t("android.update.download") else t("android.update.open_page"), color = Color.White) }
                }
                if (u.apkUrl.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        t("android.update.install_hint"),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center
                    )
                }
                TextButton(onClick = {
                    AppUpdateChecker.setDisabled(context, true)
                    disabled = true
                    update = null
                }) {
                    Text(t("android.update.turn_off"), fontSize = 12.sp, color = Color.White.copy(alpha = 0.45f))
                }
            }
        }
    }

    if (update == null && disabled && showOffBadge) {
        TextButton(
            modifier = modifier,
            onClick = {
                AppUpdateChecker.setDisabled(context, false)
                disabled = false
                checkKey++
            }
        ) {
            Text(t("android.update.off_badge"), fontSize = 12.sp, color = Color.White.copy(alpha = 0.4f))
        }
    }
}
