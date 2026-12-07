package com.example.unifood.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.theme.DoradoMarca
import com.example.unifood.ui.theme.RojoCerrada
import com.example.unifood.ui.theme.RojoCerradaFondo
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.TealOscuro
import com.example.unifood.ui.theme.TextoSecundario

@Composable
fun LoginScreen(viewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LoginContent(
        state = state,
        onModo = viewModel::cambiarModo,
        onNombre = viewModel::onNombre,
        onCorreo = viewModel::onCorreo,
        onContrasena = viewModel::onContrasena,
        onConfirmacion = viewModel::onConfirmacion,
        onEnviar = viewModel::enviar,
        onDemo = viewModel::usarCuentaDemo
    )
}

/** Composable sin estado: recibe el estado y emite eventos (probado en LoginScreenTest). */
@Composable
fun LoginContent(
    state: AuthUiState,
    onModo: (ModoAuth) -> Unit,
    onNombre: (String) -> Unit,
    onCorreo: (String) -> Unit,
    onContrasena: (String) -> Unit,
    onConfirmacion: (String) -> Unit,
    onEnviar: () -> Unit,
    onDemo: () -> Unit
) {
    val registro = state.modo == ModoAuth.REGISTRO
    var verContrasena by rememberSaveable { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(TealOscuro, TealMarca, MaterialTheme.colorScheme.background), endY = 1800f))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.size(76.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Restaurant, null, tint = TealMarca, modifier = Modifier.size(40.dp)) }
            Spacer(Modifier.height(12.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) { append("Uni") }
                    withStyle(SpanStyle(color = DoradoMarca, fontWeight = FontWeight.Bold)) { append("Food") }
                },
                fontSize = 36.sp
            )
            Text(
                "Las cafeterías del campus en tu bolsillo",
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SecondaryTabRow(selectedTabIndex = if (registro) 1 else 0, containerColor = Color.Transparent) {
                    Tab(
                        selected = !registro, onClick = { onModo(ModoAuth.INICIAR_SESION) },
                        text = { Text("Iniciar sesión", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = registro, onClick = { onModo(ModoAuth.REGISTRO) },
                        text = { Text("Crear cuenta", fontWeight = FontWeight.SemiBold) }
                    )
                }
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (registro) {
                        Campo(
                            valor = state.nombre, onValor = onNombre, etiqueta = "Nombre completo",
                            icono = Icons.Filled.Person, error = state.errorNombre, tag = "campo_nombre"
                        )
                    }
                    Campo(
                        valor = state.correo, onValor = onCorreo, etiqueta = "Correo institucional",
                        icono = Icons.Filled.Email, error = state.errorCorreo, tag = "campo_correo",
                        teclado = KeyboardType.Email
                    )
                    Campo(
                        valor = state.contrasena, onValor = onContrasena, etiqueta = "Contraseña",
                        icono = Icons.Filled.Lock, error = state.errorContrasena, tag = "campo_contrasena",
                        teclado = KeyboardType.Password, oculto = !verContrasena,
                        accionFinal = {
                            IconButton(onClick = { verContrasena = !verContrasena }) {
                                Icon(
                                    if (verContrasena) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (verContrasena) "Ocultar contraseña" else "Mostrar contraseña"
                                )
                            }
                        },
                        ultimo = !registro, onDone = onEnviar
                    )
                    if (registro) {
                        Campo(
                            valor = state.confirmacion, onValor = onConfirmacion, etiqueta = "Confirmar contraseña",
                            icono = Icons.Filled.Lock, error = state.errorConfirmacion, tag = "campo_confirmacion",
                            teclado = KeyboardType.Password, oculto = !verContrasena, ultimo = true, onDone = onEnviar
                        )
                        Text(
                            "Mínimo 8 caracteres con letras y números.",
                            style = MaterialTheme.typography.bodySmall, color = TextoSecundario
                        )
                    }

                    if (state.errorGeneral != null) {
                        Surface(color = RojoCerradaFondo, shape = RoundedCornerShape(12.dp)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.ErrorOutline, null, tint = RojoCerrada)
                                Spacer(Modifier.width(8.dp))
                                Text(state.errorGeneral, color = RojoCerrada, modifier = Modifier.testTag("error_general"))
                            }
                        }
                    }

                    Button(
                        onClick = onEnviar,
                        enabled = !state.cargando,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("boton_enviar"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (state.cargando) {
                            CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(if (registro) "Crear cuenta" else "Entrar", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        }
                    }
                    if (!registro) {
                        OutlinedButton(onClick = onDemo, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Text("Usar cuenta de demostración")
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Tu contraseña nunca se guarda en texto plano (hash PBKDF2).",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun Campo(
    valor: String,
    onValor: (String) -> Unit,
    etiqueta: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    error: String?,
    tag: String,
    teclado: KeyboardType = KeyboardType.Text,
    oculto: Boolean = false,
    accionFinal: (@Composable () -> Unit)? = null,
    ultimo: Boolean = false,
    onDone: () -> Unit = {}
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(icono, null) },
        trailingIcon = accionFinal,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = if (ultimo) ImeAction.Done else ImeAction.Next),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}
