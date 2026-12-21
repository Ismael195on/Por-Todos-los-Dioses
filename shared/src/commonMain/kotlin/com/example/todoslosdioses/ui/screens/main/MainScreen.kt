package com.example.todoslosdioses.ui.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.registrarLog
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

        //comprobamos que usuario no sea nulo
        //porque al cerrar sesion crashea al poner el usuario a null
        //y pedir el nombre

        if (usuario != null){

            Text(
                text = "Bienvenid@ ${usuario.name}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            //Se eliminaron todos los botones y se trasladaron
            //al ModelDrawer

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

            Text(
                text = "Usa el menú para acceder a las opciones disponibles.",
                style = MaterialTheme.typography.bodyMedium
            )

        }
    }
}
