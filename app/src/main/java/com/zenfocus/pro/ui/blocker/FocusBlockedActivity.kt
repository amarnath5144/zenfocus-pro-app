package com.zenfocus.pro.ui.blocker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenfocus.pro.MainActivity
import com.zenfocus.pro.data.model.SanataniThemeMode
import com.zenfocus.pro.service.FocusSessionStateHolder
import com.zenfocus.pro.ui.components.BonsaiCanvas
import com.zenfocus.pro.ui.components.SanataniBackground
import com.zenfocus.pro.ui.screens.formatTimer
import com.zenfocus.pro.ui.theme.MutedSage
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.SacredCream
import com.zenfocus.pro.ui.theme.WarmAmber
import com.zenfocus.pro.ui.theme.ZenFocusTheme

class FocusBlockedActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val liveState by FocusSessionStateHolder.state.collectAsStateWithLifecycle()

            ZenFocusTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    SanataniBackground(
                        themeMode = SanataniThemeMode.SACRED_OM,
                        dimness = 0.65f,
                        customImagePath = null
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        BonsaiCanvas(
                            accentGlow = true,
                            modifier = Modifier.size(150.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "App Guarded",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmAmber
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Stay anchored to your Sankalpa. Your focus session is still active.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedSage,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = formatTimer(liveState.remainingSeconds),
                            style = MaterialTheme.typography.displayLarge,
                            color = SacredCream
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = {
                                val intent = Intent(this@FocusBlockedActivity, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                }
                                startActivity(intent)
                                finish()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaffronGold,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("return_to_zenfocus_button")
                        ) {
                            Text("Return to ZenFocus Pro")
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_BLOCKED_PACKAGE = "extra_blocked_package"
    }
}
