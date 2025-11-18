package com.example.examen1erparcial

import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import com.example.examen1erparcial.databinding.ActivityMainBinding
import java.text.SimpleDateFormat

class MainActivity : AppCompatActivity() {
    lateinit var mibiding: ActivityMainBinding
    //Defino un mutableList de Lista_compta, para poder almacenar todas las listas de la compra
    val mis_listas_compra = mutableListOf<Lista_Compra>()
    var mi_lista_compra_actual : Lista_Compra? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mibiding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(mibiding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        toolbar.title="LISTA DE LA COMPRA"
        toolbar.setTitleTextColor(resources.getColor(android.R.color.white, theme))
        setSupportActionBar(toolbar)
        findViewById<EditText>(R.id.editTextImporte).toString().toDoubleOrNull()

        inicialiar_componentes()

        /* Ejemplo para ver como funciona el filtrar
        //Creo un objeto de la clase Lista Compra
        var milista_compra = Lista_Compra(Calendar.getInstance().time)
        milista_compra.agregar_producto(Producto_Cesta("Galletas", TipoProducto.COMIDA, 2.0))

        //Filtro los productos con precio mayor que 10
        var milista_filtrada = milista_compra.filtrar_productos {
            it.precio > 10
        }

        //Filtrar los productos cuyo primer caracter del nombre del producto es A
        milista_compra.filtrar_productos {
            it.nombre.get(0)=='A'
        }
        */


    }

    private fun inicialiar_componentes(){
        //DatePickerDialog
        mibiding.editTextDate.setOnClickListener {
            //Abrimos el DatePicketDialog
            //Obtener fecha actual
            val calendario = Calendar.getInstance()

            //Instancio un objeto datePickerDialog
            val midatepicker = DatePickerDialog(this,{vista, anno, mes, dia ->
                mibiding.editTextDate.setText("$dia-${mes+1}-$anno")

                //Aqui voy a gestionar si existe una lista de la compra con la fecha seleccionada
                SimpleDateFormat()
                mis_listas_compra.find { it.fecha ==  }

            }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_YEAR))

            //Muestro el datePcikerDialog
            midatepicker.show()
        }
        //Spinner
        //Definimos un ArrayAdapter
        var miarrayAdapter = ArrayAdapter<TipoProducto>(this, android.R.layout.simple_spinner_item,
            TipoProducto.values())
        //Definir el layout cuando se despliega el spinner
        miarrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        //Vinculo el arrayAdapter con el spinner
        mibiding.spinner.adapter = miarrayAdapter
        //Deshabilitar botones recorrido
        mibiding.buttonAnadir.isEnabled=false
        mibiding.buttonAtras.isEnabled=false
        mibiding.buttonAdelante.isEnabled=false

        //Controlar cuando escribo
        //Si estan vacios los campos
        mibiding.editTextNombre.addTextChangedListener {
            habilitar_boton_anadir()
            }
        mibiding.editTextImporte.addTextChangedListener {
            habilitar_boton_anadir()
        }
        mibiding.editTextDate.addTextChangedListener {
            habilitar_boton_anadir()
        }
        }

        fun habilitar_boton_anadir(){
            if ((!mibiding.editTextNombre.text.isEmpty()) && (!mibiding.editTextImporte.text.isEmpty())
                && (!mibiding.editTextDate.text.isEmpty())){
                //Habilitar el boton añadir producto
                mibiding.buttonAnadir.isEnabled = true
            } else {
                mibiding.buttonAnadir.isEnabled = false
            }
        }
}