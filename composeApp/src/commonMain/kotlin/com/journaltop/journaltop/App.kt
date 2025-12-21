package com.journaltop.journaltop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import kotlinx.coroutines.launch

@Composable
@Preview
fun App() {
    val scope = rememberCoroutineScope()
    var key by remember { mutableStateOf("") }
    AppTheme {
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
            Button(onClick = { scope.launch {key = AuthKeyFetcher.fetchApplicationKey()}}) {
                Text("Войти!")
            }
            Text(text = key)
        }
    }
}
