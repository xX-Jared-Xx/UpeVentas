package com.example.upeventas

import android.content.res.ColorStateList
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat

class InformacionActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var tv1 : TextView
    private lateinit var tv2 : TextView
    private lateinit var tv3 : TextView
    private lateinit var tv4 : TextView
    private lateinit var tv5 : TextView
    private lateinit var tv6 : TextView
    private lateinit var tv7 : TextView
    private lateinit var tv8 : TextView
    private lateinit var mainbg : LinearLayout
    private lateinit var card : CardView
    private lateinit var sensorManager: SensorManager

    private var sensorLuz: Sensor? = null;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_informacion)

        tv1 = findViewById(R.id.tv1)
        tv2 = findViewById(R.id.tv2)
        tv3 = findViewById(R.id.tv3)
        tv4 = findViewById(R.id.tv4)
        tv5 = findViewById(R.id.tv5)
        tv6 = findViewById(R.id.tv6)
        tv7 = findViewById(R.id.tv7)
        tv8 = findViewById(R.id.tv8)
        mainbg = findViewById(R.id.mainbg)
        card = findViewById(R.id.card)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        //Seleccionar el sensor de luz
        sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        //Validar si el sensor se encuentra en el dispositivo
        if(sensorLuz == null){
            Toast.makeText(this, "No hay sensor de luz",
                Toast.LENGTH_SHORT).show()
        }

    }

    //METODOS OBLIGATORIOS PARA EL USO DE SENSORES
    override fun onSensorChanged(event: SensorEvent?) {
        if(event?.sensor?.type == Sensor.TYPE_LIGHT){
            // variable que guarde la informacion del sensor
            val valorLuz = event.values[0]
            if(valorLuz < 50){
                cambiarTema("Oscuro")
            }else{
                cambiarTema("Claro")
            }
        }
    }

    fun cambiarTema(tema: String){
        if(tema == "Claro"){
            mainbg.setBackgroundColor(Color.parseColor("#F6E6FF"))
            ViewCompat.setBackgroundTintList(
                card,
                ColorStateList.valueOf(Color.WHITE)
            )
            tv1.setTextColor(Color.parseColor("#29136D"))
            tv2.setTextColor(Color.parseColor("#29136D"))
            tv3.setTextColor(Color.parseColor("#29136D"))
            tv4.setTextColor(Color.parseColor("#29136D"))
            tv5.setTextColor(Color.parseColor("#29136D"))
            tv6.setTextColor(Color.parseColor("#29136D"))
            tv7.setTextColor(Color.parseColor("#29136D"))
            tv8.setTextColor(Color.parseColor("#29136D"))
        }else{
            mainbg.setBackgroundColor(Color.parseColor("#1D1223"))
            ViewCompat.setBackgroundTintList(
                card,
                ColorStateList.valueOf(Color.parseColor("#2E2A3E"))
            )
            tv1.setTextColor(Color.WHITE)
            tv2.setTextColor(Color.WHITE)
            tv3.setTextColor(Color.WHITE)
            tv4.setTextColor(Color.WHITE)
            tv5.setTextColor(Color.WHITE)
            tv6.setTextColor(Color.WHITE)
            tv7.setTextColor(Color.WHITE)
            tv8.setTextColor(Color.WHITE)
        }
    }

    //METODO PARA MEDIR EL VALOR MATEMATICO DEL SENSOR
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }

    //METODO PARA DETENER EL USO DEL SENSOR
    override fun onResume() {
        super.onResume()
        sensorLuz?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

    }
}