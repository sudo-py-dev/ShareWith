package com.share.with.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import com.share.with.MainActivity
import com.share.with.R
import com.share.with.state.AppState
import com.share.with.ui.components.AppLocale
import com.share.with.ui.theme.Alpha
import com.share.with.ui.theme.AppShapes
import com.share.with.ui.theme.FontSizes
import com.share.with.ui.theme.ShareWithTheme
import com.share.with.ui.theme.Size
import com.share.with.ui.theme.Spacing

class CrashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AppState.loadLanguage(this)
        val errorMessageExtra = intent.getStringExtra("error_message")
        val stackTraceExtra = intent.getStringExtra("stack_trace")

        setContent {
            AppLocale(AppState.selectedLanguage) {
            val errorMessage = errorMessageExtra ?: stringResource(R.string.crash_unknown_error)
            val stackTrace = stackTraceExtra ?: stringResource(R.string.crash_no_stack_trace)
            ShareWithTheme {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                ) { padding ->
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(Spacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            modifier = Modifier.size(Size.hero),
                            tint = MaterialTheme.colorScheme.error,
                        )

                        Spacer(modifier = Modifier.height(Spacing.xl))

                        Text(
                            text = stringResource(R.string.crash_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )

                        Spacer(modifier = Modifier.height(Spacing.sm))

                        Text(
                            text = stringResource(R.string.crash_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = Alpha.strong),
                        )

                        Spacer(modifier = Modifier.height(Spacing.xl))

                        Card(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = Size.logMaxHeight),
                            shape = AppShapes.medium,
                            colors =
                                CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = Alpha.soft),
                                ),
                        ) {
                            val scrollState = rememberScrollState()
                            Column(
                                modifier =
                                    Modifier
                                        .padding(Spacing.lg)
                                        .verticalScroll(scrollState),
                            ) {
                                Text(
                                    text = errorMessage,
                                    style =
                                        MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error,
                                        ),
                                )
                                Spacer(modifier = Modifier.height(Spacing.sm))
                                Text(
                                    text = stackTrace,
                                    style =
                                        MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            textDirection = TextDirection.Ltr,
                                            fontSize = FontSizes.caption,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Spacing.xxl))

                        Button(
                            onClick = {
                                val intent =
                                    Intent(this@CrashActivity, MainActivity::class.java).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                    }
                                startActivity(intent)
                                finish()
                            },
                            modifier = Modifier.fillMaxWidth().height(Size.button),
                            shape = AppShapes.medium,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                ),
                        ) {
                            Icon(Icons.Default.Home, contentDescription = null)
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text(stringResource(R.string.crash_restart_button))
                        }
                    }
                }
            }
            }
        }
    }
}
