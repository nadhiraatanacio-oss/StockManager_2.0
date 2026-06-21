package com.tecsup.stockmanager.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.stockmanager.StockManagerApp
import com.tecsup.stockmanager.ui.theme.CoralLight
import com.tecsup.stockmanager.ui.theme.CoralPrimary
import com.tecsup.stockmanager.ui.theme.Rojo
import com.tecsup.stockmanager.ui.theme.TextDark
import com.tecsup.stockmanager.ui.theme.TextMutedWarm
import com.tecsup.stockmanager.ui.theme.WarmWhite
import com.tecsup.stockmanager.viewmodel.AuthViewModel
import com.tecsup.stockmanager.viewmodel.ViewModelFactory

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CoralPrimary,
    unfocusedBorderColor = Color(0xFFFFD4C2),
    focusedLabelColor = CoralPrimary,
    unfocusedLabelColor = TextMutedWarm,
    focusedTextColor = TextDark,
    unfocusedTextColor = TextDark,
    cursorColor = CoralPrimary,
    unfocusedContainerColor = WarmWhite,
    focusedContainerColor = WarmWhite
)

@Composable
fun AuthScreen(
    onLoginExitoso: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as StockManagerApp
    val viewModel: AuthViewModel = viewModel(
        factory = ViewModelFactory(app.repository, app.authRepository)
    )
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.autenticado) {
        if (uiState.autenticado) onLoginExitoso()
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(CoralPrimary, CoralLight, Color(0xFFFFB347)))),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhite
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CoralPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Inventory2, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(34.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("StockManager", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (uiState.esRegistro) "Crea tu cuenta" else "Inicia sesión para continuar",
                    fontSize = 13.sp, color = TextMutedWarm
                )
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = uiState.correo,
                    onValueChange = viewModel::onCorreoChange,
                    label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(Icons.Default.Mail, null, tint = CoralPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.contrasena,
                    onValueChange = viewModel::onContrasenaChange,
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = CoralPrimary) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )

                if (uiState.error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(uiState.error ?: "", color = Rojo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = viewModel::enviar,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralPrimary,
                        contentColor = WarmWhite,
                        disabledContainerColor = CoralPrimary.copy(alpha = 0.4f)
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = WarmWhite)
                    } else {
                        Text(
                            if (uiState.esRegistro) "Crear cuenta" else "Iniciar sesión",
                            fontWeight = FontWeight.ExtraBold, fontSize = 15.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    TextButton(onClick = viewModel::alternarModo) {
                        Text(
                            if (uiState.esRegistro) "¿Ya tienes cuenta? Inicia sesión"
                            else "¿No tienes cuenta? Regístrate",
                            color = CoralPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
