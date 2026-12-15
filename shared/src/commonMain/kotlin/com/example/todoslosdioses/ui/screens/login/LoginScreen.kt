package com.example.todoslosdioses.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.ui.screens.login.LoginViewModel

@Composable
fun LoginScreen (
    LoginViewModel: LoginViewModel = viewModel { LoginViewModel() }
) {

    val email by LoginViewModel.email.collectAsState()
    val pass by LoginViewModel.pass.collectAsState()
    val emailError by LoginViewModel.emailError.collectAsState()
    val passError by LoginViewModel.passError.collectAsState()
    val isSaving by LoginViewModel.isSaving.collectAsState()
    val mensaje by LoginViewModel.mensaje.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Iniciar sesión",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = registroViewModel::onEmailChange,
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = emailError != null,
            supportingText = {
                if (emailError != null) {
                    Text(emailError ?: "")
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = pass,
            onValueChange = registroViewModel::onPassChange,
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = passError != null,
            supportingText = {
                if (passError != null) {
                    Text(passError ?: "")
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = registroViewModel::registrar,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            Text(
                //Cambiar el texto del boton, si esta intentando guardar un usuario
                //el texto cambia a Registrando...
                if (isSaving) {"Iniciando sesión..."}
                else {"Iniciar sesión"}
            )
        }

        if (mensaje != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = mensaje ?: "",
                color = if (registrado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "¿Ya tienes una cuenta?")
            TextButton(onClick = onRegistroClick) {
                Text("Iniciar sesión")
            }
        }
    }

}