package com.example.oursour.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.oursour.viewmodel.PagoViewModel

@Composable
fun PagoScreen(
    onPagoRealizado: () -> Unit,
    onVolver: () -> Unit,
    pagoViewModel: PagoViewModel = viewModel()
) {
    PantallaConBarra(titulo = "Pago", onVolver = onVolver) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = pagoViewModel.pedido, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Monto a pagar: ${formatearPesos(pagoViewModel.monto)}",
                style = MaterialTheme.typography.bodyLarge
            )


            TituloSeccion("Método de pago")
            pagoViewModel.opciones.forEach { opcion ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = pagoViewModel.metodo == opcion,
                        onClick = { pagoViewModel.cambiarMetodo(opcion) }
                    )
                    Text(text = opcion, style = MaterialTheme.typography.bodyLarge)
                }
            }

            if (pagoViewModel.esCredito) {
                TituloSeccion("Cuotas")
                pagoViewModel.cuotasDisponibles.forEach { n ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = pagoViewModel.cuotas == n,
                            onClick = { pagoViewModel.cambiarCuotas(n) }
                        )
                        Text(
                            text = "${n}x de ${formatearPesos(pagoViewModel.monto / n)}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }


            TituloSeccion("Tarjeta")
            OutlinedTextField(
                value = pagoViewModel.numeroTarjeta,
                onValueChange = { pagoViewModel.cambiarNumeroTarjeta(it) },
                label = { Text("Número de tarjeta") },
                singleLine = true,
                isError = pagoViewModel.errorTarjeta,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            if (pagoViewModel.errorTarjeta) {
                Text(
                    text = "El número debe tener entre 13 y 19 dígitos",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (pagoViewModel.esPruebaRechazada) {
                Text(
                    text = "Para simular un rechazo, usa un número que termine en 0000",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (pagoViewModel.textoVisible) {
                Text(
                    text = "ingrese un metodo de pago",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    pagoViewModel.textoVisible = false
                    val validador = pagoViewModel.pagar()
                    if (validador) {
                        pagoViewModel.confirmarPago(onFin = onPagoRealizado)
                    } else {
                        pagoViewModel.textoVisible = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(5.dp)
            ) {
                Text(text = "Pagar")
            }
        }
    }
}