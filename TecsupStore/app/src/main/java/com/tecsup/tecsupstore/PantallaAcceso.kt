package com.tecsup.tecsupstore

import android.content.Context
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest

data class Usuario(val nombre: String, val correo: String)

// Cuentas guardadas en el propio celular (suficiente para un laboratorio, no para producción)
object Cuentas {
    private fun prefs(c: Context) = c.getSharedPreferences("cuentas", Context.MODE_PRIVATE)

    private fun cifrar(correo: String, clave: String) =
        MessageDigest.getInstance("SHA-256")
            .digest("$correo:$clave".toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun actual(c: Context): Usuario? {
        val correo = prefs(c).getString("sesion", null) ?: return null
        val nombre = prefs(c).getString("nombre_$correo", null) ?: return null
        return Usuario(nombre, correo)
    }

    fun registrar(c: Context, nombre: String, correo: String, clave: String): Usuario? {
        if (prefs(c).contains("clave_$correo")) return null
        prefs(c).edit()
            .putString("nombre_$correo", nombre)
            .putString("clave_$correo", cifrar(correo, clave))
            .putString("sesion", correo)
            .apply()
        return Usuario(nombre, correo)
    }

    fun ingresar(c: Context, correo: String, clave: String): Usuario? {
        if (prefs(c).getString("clave_$correo", null) != cifrar(correo, clave)) return null
        prefs(c).edit().putString("sesion", correo).apply()
        return actual(c)
    }

    fun salir(c: Context) = prefs(c).edit().remove("sesion").apply()

    fun leerFavoritos(c: Context, correo: String): List<Int> =
        prefs(c).getStringSet("favs_$correo", emptySet()).orEmpty().map { it.toInt() }

    fun guardarFavoritos(c: Context, correo: String, ids: List<Int>) =
        prefs(c).edit().putStringSet("favs_$correo", ids.map { it.toString() }.toSet()).apply()
}

@Composable
fun PantallaAcceso(onEntrar: (Usuario) -> Unit) {
    val context = LocalContext.current
    var esRegistro by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var verClave by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun enviar() {
        val mail = correo.trim().lowercase()
        error = when {
            esRegistro && nombre.isBlank() -> "Escribe tu nombre"
            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() -> "Correo no válido"
            clave.length < 6 -> "La contraseña debe tener 6 caracteres o más"
            else -> ""
        }
        if (error.isNotEmpty()) return

        val usuario =
            if (esRegistro) Cuentas.registrar(context, nombre.trim(), mail, clave)
            else Cuentas.ingresar(context, mail, clave)

        if (usuario != null) onEntrar(usuario)
        else error = if (esRegistro) "Ese correo ya está registrado" else "Correo o contraseña incorrectos"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Primario, PrimarioOscuro)))
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Box(
            modifier = Modifier.size(88.dp).background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🛍️", fontSize = 40.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text("TECSUP Store", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Todo para tu vida de estudiante", color = PrimarioClaro)
        Spacer(Modifier.height(28.dp))

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (esRegistro) "Crea tu cuenta" else "Iniciar sesión",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (esRegistro) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation =
                        if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { verClave = !verClave }) {
                            Text(if (verClave) "Ocultar" else "Ver")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = { enviar() },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(if (esRegistro) "Registrarme" else "Ingresar")
                }
                TextButton(
                    onClick = { esRegistro = !esRegistro; error = "" },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(if (esRegistro) "Ya tengo cuenta" else "¿No tienes cuenta? Regístrate")
                }
            }
        }
    }
}
