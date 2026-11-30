package com.proyect.barberstudio.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proyect.barberstudio.R
import com.proyect.barberstudio.ui.theme.BarberStudioTheme

// Se muestra mientras esperamos la respuesta de internet.
@Composable
fun PantallaCargando() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator() // el circulito que gira
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.api_cargando),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Se muestra si la petición falló. "onReintentar" avisa hacia afuera que tocaron el botón.
@Composable
fun PantallaError(onReintentar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.api_error_titulo),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.api_error_mensaje),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onReintentar) {
            Text(text = stringResource(R.string.api_reintentar))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaCargandoPreview() {
    BarberStudioTheme {
        PantallaCargando()
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaErrorPreview() {
    BarberStudioTheme {
        PantallaError(onReintentar = {})
    }
}