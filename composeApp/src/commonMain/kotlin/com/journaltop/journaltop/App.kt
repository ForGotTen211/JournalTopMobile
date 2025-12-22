package com.journaltop.journaltop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.journaltop.journaltop.auth.AuthKeyFetcher
import com.journaltop.journaltop.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

import journaltop.composeapp.generated.resources.Res
import journaltop.composeapp.generated.resources.compose_multiplatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

val store = CoroutineScope(SupervisorJob()).createStore()

@Composable
@Preview
fun App() {
    var authenticated by remember { mutableStateOf(false) }
    AppTheme {
        if (!authenticated) {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .safeContentPadding()
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                OutlinedTextField(
                    state = rememberTextFieldState(),
                    label = { Text("Логин") }
                )
                OutlinedTextField(
                    state = rememberTextFieldState(),
                    label = { Text("Пароль") }
                )
                Button(onClick = { authenticated = true }) {
                    Text("Войти!")
                }
            }
        } else {
            Text("THERE IS MAIN WINDOW")
        }
    }
}

