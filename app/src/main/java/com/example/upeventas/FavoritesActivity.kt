package com.example.upeventas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import com.bumptech.glide.Glide
import com.example.upeventas.model.PlatilloFavorito
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class FavoritesActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    private lateinit var auth: FirebaseAuth
    private lateinit var credentialManager : CredentialManager

    private lateinit var gridFavoritos : GridLayout
    private lateinit var tvEstadoFavoritos : TextView
    private lateinit var dbHelper : Databasehelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorites)

        bottomNavigation = findViewById(R.id.bottomNavigation)

        auth = FirebaseAuth.getInstance()
        credentialManager = CredentialManager.create(this)

        gridFavoritos = findViewById(R.id.gridFavoritos)
        tvEstadoFavoritos = findViewById(R.id.tvEstadoFavoritos)
        dbHelper = Databasehelper(this)

        menuNavegacion()
        consultaFavoritos()
    }

    override fun onResume() {
        super.onResume()
        consultaFavoritos()
    }

    private fun menuNavegacion(){

        //Verificar la opcion seleccionada del menu
        bottomNavigation.selectedItemId = R.id.nav_fav

        bottomNavigation.setOnItemSelectedListener { item ->
            when(item.itemId){
                R.id.nav_inicio -> {
                    val intent = Intent(this, ProduVendedorActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_fav -> {
                    true
                }
                else -> false
            }
        }
    }

    private fun mostrarPlatillosFavoritos(favoritos:List<PlatilloFavorito>){
        //Ciclo para recorrer la consulta de l BD
        for(platillo in favoritos){
            val vistaPlatillo = layoutInflater.inflate(R.layout.item_favorito, gridFavoritos, false
            )
            val imgFavorito= vistaPlatillo.findViewById<ImageView>(R.id.imgFavorito)
            Glide.with(this)
                .load(platillo.imagen)
                .centerCrop()
                .into(imgFavorito)

            // Evento para que el usuario acceda a los platillos individuales
            vistaPlatillo.setOnClickListener {
                val intent = Intent(this, DetailsActivity::class.java)
                intent.putExtra("ID_PLATILLO", platillo.platilloId)
                intent.putExtra("NOMBRE_PLATILLO", platillo.nombrePlatillo)
                intent.putExtra("CATEGORIA_PLATILLO", platillo.categoria)
                intent.putExtra("INSTRUCCIONES_PLATILLO", platillo.instrucciones)
                intent.putExtra("IMAGEN_PLATILLO", platillo.imagen)
                startActivity(intent)
            }
            gridFavoritos.addView(vistaPlatillo)

        }
    }
    //Metodo para la consulta
    private fun consultaFavoritos(){
        val favoritos = dbHelper.obtenerPlatillosFavoritos()
        // Mostrar los Albumes y sus imagenes en el GridLayout
        gridFavoritos.removeAllViews()
        //Validar que los elementos tengan un registro en la DB
        if(favoritos.isEmpty()){
            tvEstadoFavoritos.visibility = View.VISIBLE
            tvEstadoFavoritos.text = "( i ) Opps! Parece que no has comido"
        }else{
            tvEstadoFavoritos.visibility = View.GONE
            mostrarPlatillosFavoritos(favoritos)
        }
    }
}