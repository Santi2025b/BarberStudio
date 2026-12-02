package com.proyect.barberstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proyect.barberstudio.ui.navigation.AppNavigation
import com.proyect.barberstudio.ui.screen.auth.RegisterContent
import com.proyect.barberstudio.ui.screen.auth.RegisterUiState
import com.proyect.barberstudio.ui.theme.BarberStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BarberStudioTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    BarberStudioTheme {
        // RegisterScreen ahora necesita un ViewModel con base de datos: en la vista previa se usa RegisterContent.
        RegisterContent(
            uiState = RegisterUiState(),
            onRegistered = {},
            onClose = {},
            onEmailChange = {},
            onPasswordChange = {},
            onNombreChange = {},
            onTelefonoChange = {}
        )
    }
}
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BarberStudioTheme {
        Greeting("Android")
    }
}