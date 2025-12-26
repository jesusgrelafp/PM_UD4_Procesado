package com.example.pm_ud4_procesado

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Scaffold () {
                ImageTransformApp(Modifier.padding(it))
            }
        }
    }
}

@Composable
fun ImageTransformApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var convertedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val imageDir = context.filesDir

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Conversión de imagen JPG → PNG", style = MaterialTheme.typography.titleLarge)

        Button(onClick = {
            // Cargamos una imagen desde la carpeta assets (src/main/assets)
            val inputStream = context.assets.open("android.jpg")
            val bitmap = BitmapFactory.decodeStream(inputStream)
            originalBitmap = bitmap

            // Guardamos la versión PNG
            val outputFile = File(imageDir, "android_convertida.png")
            val output = FileOutputStream(outputFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, output)
            output.close()

            // Leemos la imagen convertida
            val converted = BitmapFactory.decodeFile(outputFile.absolutePath)
            convertedBitmap = converted
        }) {
            Text("Convertir imagen")
        }

        originalBitmap?.let {
            Text("Original (JPG)")
            Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(150.dp))
        }

        convertedBitmap?.let {
            Text("Convertida (PNG)")
            Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(150.dp))
        }

        convertedBitmap?.let { convertedBitmap ->

            // Título que se muestra en la interfaz
            Text("Blanco y Negro (PNG)")

            // 1. Creamos un nuevo Bitmap mutable donde se dibujará la imagen procesada
            //    Tiene el mismo tamaño que la imagen original
            val grayBitmap = Bitmap.createBitmap(
                convertedBitmap.width,
                convertedBitmap.height,
                Bitmap.Config.ARGB_8888
            )

            // 2. Creamos un Canvas asociado al nuevo Bitmap
            //    Este Canvas permite dibujar sobre la imagen
            val canvas = Canvas(grayBitmap)

            // 3. Creamos el objeto Paint con un filtro de color
            //    La saturación a 0 elimina el color (blanco y negro)
            val paint = Paint().apply {
                colorFilter = ColorMatrixColorFilter(
                    ColorMatrix().apply {
                        setSaturation(0f)
                    }
                )
            }

            // 4. Dibujamos la imagen original sobre el nuevo bitmap
            //    aplicando el filtro de escala de grises
            canvas.drawBitmap(convertedBitmap, 0f, 0f, paint)

            // 5. Mostramos la imagen ya procesada en la interfaz
            Image(
                bitmap = grayBitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(150.dp)
            )
        }

    }
}
