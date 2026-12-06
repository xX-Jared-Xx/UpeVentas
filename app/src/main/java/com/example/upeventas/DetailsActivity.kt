package com.example.upeventas


import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class DetailsActivity : AppCompatActivity() {

    companion object{
        private const val  CANAL_ID = "canal_general"
        private const val NOTIFICACION_ID = 1
        private const val CODIGO_PERMISO = 100
    }

    private lateinit var imgPortadaDetalle : ImageView
    private lateinit var btnFavorito : ImageButton
    private lateinit var  tvNombre :  TextView
    private lateinit var  tvCategoria : TextView
    private lateinit var  tvDetalle : TextView

    private lateinit var db : Databasehelper
    private  var platilloFavorito = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_details)

        imgPortadaDetalle = findViewById(R.id.imgPortadaDetalle)
        btnFavorito = findViewById(R.id.btnFavorito)
        tvNombre = findViewById(R.id.tvNombre)
        tvCategoria = findViewById(R.id.tvCategoria)
        tvDetalle = findViewById(R.id.tvDetalle)
        db = Databasehelper(this)

        mostrarInformacionPlatillo()
        /*ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }*/

        crearCanalNoti()

    }

    // metodo para mostrar la informacion
    private fun mostrarInformacionPlatillo(){

        val idPla = intent.getLongExtra("ID_PLATILLO", 0)
        val nombrePlato = intent.getStringExtra("NOMBRE_PLATILLO") ?: "Platillo desconocido"
        val categoria = intent.getStringExtra("CATEGORIA_PLATILLO") ?: "Sin Categoria"
        val instrucciones = intent.getStringExtra("INSTRUCCIONES_PLATILLO") ?: "Sin instrucciones"
        val imagen = intent.getStringExtra("IMAGEN_PLATILLO") ?: "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/65/No-Image-Placeholder.svg/330px-No-Image-Placeholder.svg.png"

        tvNombre.text = nombrePlato
        tvCategoria.text = categoria
        tvDetalle.text = "$instrucciones"

        Glide.with(this)
            .load(imagen)
            .into(imgPortadaDetalle)

        //Vertoficar que el platillo exista como favorito
        if(idPla != -1L){
            platilloFavorito = db.existePlatilloFavorito(idPla)
            if(platilloFavorito) btnFavorito.setBackgroundResource(R.drawable.megusta2)
        }

        btnFavorito.setOnClickListener {

            //platilloFavorito = !platilloFavorito

            if (platilloFavorito){
                val eliminado = db.eliminarPlatilloFavorito(idPla)
                if(eliminado) {
                    btnFavorito.setBackgroundResource(R.drawable.megusta)
                    platilloFavorito = !platilloFavorito
                    Toast.makeText(this, "$nombrePlato Eliminado de Favoritos", Toast.LENGTH_SHORT).show()
                }
            }else{
                //btnFavorito.setBackgroundResource(R.drawable.megusta1)
                //Toast.makeText(this, "$nombrePlato Eliminado de Favoritos", Toast.LENGTH_SHORT).show()

                val guardado = db.guardarPlatilloFavoritos(
                    platilloId=idPla,
                    nombrePlatillo = nombrePlato,
                    categ = categoria,
                    instruc = instrucciones,
                    img = imagen
                )

                btnFavorito.setBackgroundResource(R.drawable.megusta2)

                //Evaluar si la inserccion fue correcta
                if(guardado){
                    platilloFavorito = !platilloFavorito
                    Toast.makeText(this, "$nombrePlato Agregado a Favoritos ", Toast.LENGTH_SHORT).show()
                    mostrarNoti()
                }else{
                    Toast.makeText(this, "Ya se encuentra en Favoritos", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }

    //METODO PARA CREAR CANAL DE NOTIFICACIONES
    private fun crearCanalNoti(){

        //Evaluar el permiso del usuario para manejar notificaciones
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val canal = NotificationChannel(
                CANAL_ID,
                "Notificiaciones Generales",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            canal.description = "Canal de envio de notifiaciones sobre la BD"
            //Indicar el uso de notificaciones al sistema
            val adminNotificaciones = getSystemService(NotificationManager::class.java)
            adminNotificaciones.createNotificationChannel(canal)
        }
    }

    //METODO PARA MOSTRAR LA NOTIFIACION
    private fun mostrarNoti(){
        // VERIFICAR LOS PERMISOS SElECCIONADOS POR EL USUARIO

        //SI el usuario no ha dado permiso de enviar notifiaciones
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED)
        {
            //Volver a pedir permiso al usuario
            ActivityCompat.requestPermissions(this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                CODIGO_PERMISO)
            Toast.makeText(this, "(i) Permiso concedido ",
                Toast.LENGTH_SHORT).show()

            return
        }

        val notifiacion = NotificationCompat.Builder(this, CANAL_ID)
            .setSmallIcon(R.drawable.icon_home_menu)
            .setContentTitle("UpeVentas")
            .setContentText("Tienens nuevos platillos en tu lista de guardados")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat
            .from(this)
            .notify(
                NOTIFICACION_ID,
                notifiacion
            )
    }

}