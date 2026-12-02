package com.dhyra.browser.ui.screens

import com.dhyra.browser.ui.localization.Text



import com.dhyra.browser.core.engine.DhyraEngineInfo

import com.dhyra.browser.*

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- shared building blocks ----------

@Composable
internal fun AboutScreen(engineInfo: DhyraEngineInfo, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(cs.background).navigationBarsPadding()) {
        SubpageBar(title = "About", onBack = onBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))
            Image(
                painter = painterResource(id = com.dhyra.browser.R.drawable.dhyra_brand_art_transparent),
                contentDescription = "dhyra logo",
                modifier = Modifier.size(112.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "dhyra",
                fontSize = 22.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = cs.onSurface
            )
            Text(
                text = "Version ${BuildConfig.VERSION_NAME}",
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "A calm, minimal Android browser powered by Android System WebView.",
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(cs.surfaceVariant).padding(16.dp)) {
                Text("dhyra engine", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                Text(engineInfo.backend, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text("Provider: ${engineInfo.providerPackage}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                Text("Provider version: ${engineInfo.providerVersion}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                Text("Chromium: ${engineInfo.chromiumVersion}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Secure Web Messages: ${if (engineInfo.supportsSecureWebMessages) "Supported" else "Unavailable"} · " +
                        "space profiles: ${if (engineInfo.supportsNamedProfiles && engineInfo.supportsProfileDataDeletion) "Supported" else "Unavailable"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}
