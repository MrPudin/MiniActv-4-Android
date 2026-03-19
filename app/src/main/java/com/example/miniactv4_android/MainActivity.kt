package com.example.intentsimplicitscompose

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                ScreenIntents()
            }
        }
    }
}

@Composable
fun ScreenIntents() {
    val context = LocalContext.current
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedBitmap = uriToBitmap(context, it)
            Toast.makeText(context, "Imagen seleccionada", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            context.startActivity(intent)
            Toast.makeText(context, "Abriendo cámara", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("smsto:612345678")
                    putExtra("sms_body", "albion online es un mmorpg no lineal en el que escribes tu propia " +
                            "historia sin limitarte a seguir un camino prefijado, explora un amplio mundo abierto con cinco " +
                            "biomas unicos, todo cuanto hagas tendra su repercusíon en el mundo, con su economia orientada al " +
                            "jugador de albion los jugadores crean practicamente todo el equipo a partir de los recursos que " +
                            "consiguen, el equipo que llevas define quien eres, cambia de arma y armadura para pasar de caballero " +
                            "a mago o juego como una mezcla de ambas clases, aventurate en el mundo abierto y haz frente a los " +
                            "habitantes y las criaturas de albion, inicia expediciones o adentrate en mazmorras en las que " +
                            "encontraras enemigos aun mas dificiles, enfrentate a otros jugadores en encuentros en el mundo " +
                            "abierto, lucha por los territorios o por ciudades enteras en batallas tacticas, relajate en tu isla " +
                            "privada donde podras construir un hogar, cultivar cosechas, criar animales, unete a un gremio, todo " +
                            "es mejor cuando se trabaja en grupo [musica] adentrate ya en el mundo de albion y escribe tu propia historia")
                }
                context.startActivity(intent)
                Toast.makeText(context, "Lanzando app de SMS", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar SMS")
        }

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = ContactsContract.Contacts.CONTENT_URI
                }
                context.startActivity(intent)
                Toast.makeText(context, "Abriendo agenda de contactos", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Abrir contactos")
        }

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    type = "image/*"
                    data = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }
                context.startActivity(intent)
                Toast.makeText(context, "Abriendo galería", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Abrir galería")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    galleryLauncher.launch("image/*")
                    Toast.makeText(context, "Selecciona una imagen", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text("Elegir imagen")
            }

            selectedBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Imagen seleccionada",
                    modifier = Modifier.size(120.dp)
                )
            }
        }

        Button(
            onClick = {
                when {
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                        context.startActivity(intent)
                        Toast.makeText(context, "Abriendo cámara", Toast.LENGTH_SHORT).show()
                    }

                    else -> {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Abrir cámara")
        }
    }
}

fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT < 28) {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        } else {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}