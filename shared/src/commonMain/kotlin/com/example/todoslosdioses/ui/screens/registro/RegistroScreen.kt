package com.example.todoslosdioses.ui.screens.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RegistroScreen(
    onIniciarSesionClick: () -> Unit = {},
    onRegistroSuccess: () -> Unit = {},
    modifier: Modifier = Modifier,
    registroViewModel: RegistroViewModel = viewModel { RegistroViewModel() }
) {
    var passwordVisible by remember { mutableStateOf(false) }

    val nombre by registroViewModel.nombre.collectAsState()
    val email by registroViewModel.email.collectAsState()
    val pass by registroViewModel.pass.collectAsState()
    val nombreError by registroViewModel.nombreError.collectAsState()
    val emailError by registroViewModel.emailError.collectAsState()
    val passError by registroViewModel.passError.collectAsState()
    val isSaving by registroViewModel.isSaving.collectAsState()
    val mensaje by registroViewModel.mensaje.collectAsState()
    val registrado by registroViewModel.registrado.collectAsState()


    //lo mismo que en el LaunchedEffect... del login
    //Si la variable registrado esta en true
    //se ejecuta onRegistroSuccess UNA sola vez

    LaunchedEffect(registrado) {
        if (registrado) {
            onRegistroSuccess()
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
            text = "Crear una cuenta",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = {registroViewModel.onNombreChange(nombre)},
            label = { Text("Nombre de usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = nombreError != null,
            supportingText = {
                if (nombreError != null) {
                    Text(nombreError ?: "")
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {registroViewModel.onEmailChange(email)},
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
            onValueChange = {registroViewModel.onPassChange(pass)},
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                val description = if (passwordVisible) "Hide password" else "Show password"
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = description)
                }
            },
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
            onClick = {registroViewModel.registrar()},
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            Text(
                //Cambiar el texto del boton, si esta intentando guardar un usuario
                //el texto cambia a Registrando...
                if (isSaving) {
                    "Registrando..."
                }
                else {
                    "Registrarse"
                }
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
            TextButton(onClick = onIniciarSesionClick) {
                Text("Iniciar sesión")
            }
        }
    }
}
