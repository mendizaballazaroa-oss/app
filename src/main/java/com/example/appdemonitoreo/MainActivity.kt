package com.example.appdemonitoreo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class MainActivity : ComponentActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webClientId = "206327028300-a7bdkbu3p5gbmglfhpklgtrdvv7gd7uf.apps.googleusercontent.com"

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            var nombre by rememberSaveable { mutableStateOf<String?>(null) }
            var correo by rememberSaveable { mutableStateOf<String?>(null) }
            var foto by rememberSaveable { mutableStateOf<String?>(null) }
            var loggedIn by rememberSaveable { mutableStateOf(false) }
            var verificandoSesion by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                try {
                    val lastAccount = GoogleSignIn.getLastSignedInAccount(this@MainActivity)
                    if (lastAccount != null) {
                        nombre = lastAccount.displayName
                        correo = lastAccount.email
                        foto = lastAccount.photoUrl?.toString()
                        loggedIn = true
                    }
                } catch (e: Exception) {
                    Log.e("GoogleSignIn", "Error al recuperar cuenta previa", e)
                } finally {
                    verificandoSesion = false
                }
            }

            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    try {
                        val account = task.getResult(ApiException::class.java)
                        if (account != null) {
                            nombre = account.displayName
                            correo = account.email
                            foto = account.photoUrl?.toString()
                            loggedIn = true
                        }
                    } catch (e: ApiException) {
                        Log.e("GoogleSignIn", "Error de autenticación: ${e.statusCode}")
                    }
                }
            }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    when {
                        verificandoSesion -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        !loggedIn -> {
                            LoginScreen(onLoginClick = { launcher.launch(googleSignInClient.signInIntent) })
                        }
                        else -> {
                            MenuScreen(
                                nombre = nombre ?: "Usuario",
                                correo = correo ?: "Correo no disponible",
                                foto = foto,
                                onLogoutClick = {
                                    googleSignInClient.signOut().addOnCompleteListener {
                                        loggedIn = false
                                        nombre = null
                                        correo = null
                                        foto = null
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("BIENVENIDO", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
        Spacer(Modifier.height(50.dp))
        Button(
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
        ) {
            Text("Iniciar sesión con Google", fontSize = 16.sp)
        }
    }
}

@Composable
fun MenuScreen(nombre: String, correo: String, foto: String?, onLogoutClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text("Panel de Monitoreo", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(30.dp))

        if (!foto.isNullOrEmpty()) {
            AsyncImage(
                model = foto,
                contentDescription = "Perfil",
                modifier = Modifier.size(100.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(Modifier.size(100.dp).background(Color.Gray, CircleShape))
        }

        Spacer(Modifier.height(16.dp))
        Text(text = "Hola, $nombre", fontSize = 20.sp, fontWeight = FontWeight.Medium)
        Text(text = correo, fontSize = 14.sp, color = Color.Gray)

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
        ) {
            Text("Cerrar Sesión")
        }
    }
}