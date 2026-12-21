package com.example.todoslosdioses.ui.screens.cambiarPass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CambiarPassScreen(
    onPassChangeSuccess: () -> Unit = {},
    modifier: Modifier = Modifier,
    cambiarPassViewModel: CambiarPassViewModel = viewModel { CambiarPassViewModel() }
) {
    val oldPass by cambiarPassViewModel.oldPass.collectAsState()
    val newPass by cambiarPassViewModel.newPass.collectAsState()
    val oldPassError by cambiarPassViewModel.oldPassError.collectAsState()
    val newPassError by cambiarPassViewModel.newPassError.collectAsState()
    val isSaving by cambiarPassViewModel.isSaving.collectAsState()
    val mensaje by cambiarPassViewModel.mensaje.collectAsState()
    val cambiada by cambiarPassViewModel.cambiada.collectAsState()

    LaunchedEffect(cambiada) {
        if (cambiada) {
            onPassChangeSuccess()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Cambiar contraseña",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = oldPass,
            onValueChange = { cambiarPassViewModel.onOldPassChange(it) },
            label = { Text("Contraseña actual") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = oldPassError != null,
            supportingText = {
                if (oldPassError != null) {
                    Text(oldPassError ?: "")
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = newPass,
            onValueChange = { cambiarPassViewModel.onNewPassChange(it) },
            label = { Text("Nueva contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = newPassError != null,
            supportingText = {
                if (newPassError != null) {
                    Text(newPassError ?: "")
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { cambiarPassViewModel.cambiarPassword() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            Text(if (isSaving) "Cambiando contraseña..." else "Cambiar contraseña")
        }

        if (mensaje != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = mensaje ?: "",
                color = if (cambiada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
