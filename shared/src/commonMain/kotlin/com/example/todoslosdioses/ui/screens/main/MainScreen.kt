package com.example.todoslosdioses.ui.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.ui.screens.helpers.Sesion

@Composable
fun MainScreen(
    onVerHumanosClick: () -> Unit = {},
    onVerPruebasClick: () -> Unit = {},
    onVerAtributosClick: () -> Unit = {},
    onCrearPruebaClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {

    val usuario = Sesion.usuarioActual

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Bienvenid@ ${usuario!!.name}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        //Si es DIOS mostrara el boton
        //para acceder a la lista de sus huimanos protegidos
        if (usuario.rol == RolTipo.DIOS) {
            Spacer(modifier = Modifier.height(24.dp))
            Column() {
                Button(
                    onClick = onVerAtributosClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Panel del dios: lista de tus atributos")
                }

                Spacer(Modifier.padding(16.dp))

                Button(
                    onClick = onVerHumanosClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Panel del dios: lista de sus humanos protegidos")
                }

                Spacer(Modifier.padding(16.dp))

                Button(
                    onClick = onCrearPruebaClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Panel del dios: crear prueba")
                }
            }
        }
        //Si es Humano aparecen las tareas por hacer
        if (usuario.rol == RolTipo.HUMANO) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onVerPruebasClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mis pruebas pendientes")
            }
        }
    }
}
