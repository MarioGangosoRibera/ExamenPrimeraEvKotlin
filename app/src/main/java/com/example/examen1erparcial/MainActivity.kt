package com.example.examen1erparcial

import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import com.example.examen1erparcial.databinding.ActivityMainBinding
import java.text.SimpleDateFormat

class MainActivity : AppCompatActivity() {
    lateinit var mibinding: ActivityMainBinding
    //Defino un mutableList de Lista_compta, para poder almacenar todas las listas de la compra
    val mis_listas_compra = mutableListOf<Lista_Compra>()
    var mi_lista_compra_actual : Lista_Compra? = null
    var indice_producto = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mibinding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(mibinding.root)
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
        mibinding.editTextDate.setOnClickListener {
            //Abrimos el DatePicketDialog
            //Obtener fecha actual
            val calendario = Calendar.getInstance()

            //Instancio un objeto datePickerDialog
            val midatepicker = DatePickerDialog(this,{vista, anno, mes, dia ->
                //Aqui modifico el valor de la fecha del EditText
                mibinding.editTextDate.setText("$dia-${mes+1}-$anno")

                //Aqui voy a gestionar si existe una lista de la compra con la fecha seleccionada
                var fecha_compra = SimpleDateFormat("dd-MM-yyyy").parse("$dia-${mes+1}-$anno")
                mi_lista_compra_actual=mis_listas_compra.find {lista_Compra -> lista_Compra.fecha == fecha_compra }
                if (mi_lista_compra_actual!=null){
                    //Existe una lista de la compra con esa fecha
                    val builder= AlertDialog.Builder(this)
                    builder.run {
                        setMessage("Ya hay una lista de la compra con esa fecha")
                        setTitle("Lista comptra")
                        setPositiveButton("Aceptar"){
                            _,_->
                        }
                        create().show()
                    }
                    //Calculamos el importe y lo mostramos
                    mibinding.textViewImporte.text="IMPORTE TOTAL: ${mi_lista_compra_actual!!.calcularTotal()}"
                    //Habilito el boton de avanzar si hay mas de 1 producto
                    mibinding.buttonAdelante.isEnabled=(mi_lista_compra_actual!!.obtener_productos_cesta().size>1)

                    //Inicializo una variable que me permite recorrer los productos de la lista
                    indice_producto = 0
                    //Si existe un producto en esa lista, muestro el producto inicial
                    if (mi_lista_compra_actual!!.obtener_productos_cesta().size>=1){
                        val producto_cesta = mi_lista_compra_actual!!.obtener_productos_cesta().get(0)
                        //Muestro el tipo
                        mibinding.spinner.setSelection(producto_cesta.tipo.ordinal)
                        //Muestro el nombre
                        mibinding.editTextNombre.setText(producto_cesta.nombre.toString())
                        //Muestro el precio
                        mibinding.editTextImporte.setText(producto_cesta.precio.toString())
                    } else { //No existe una lista de la compra con esa fecha
                        mi_lista_compra_actual = Lista_Compra(fecha_compra)
                        //La añado a las listas
                        mis_listas_compra.add(mi_lista_compra_actual!!)
                    }
                }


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
        mibinding.spinner.adapter = miarrayAdapter
        //Deshabilitar botones recorrido
        mibinding.buttonAnadir.isEnabled=false
        mibinding.buttonAtras.isEnabled=false
        mibinding.buttonAdelante.isEnabled=false

        //Controlar cuando escribo
        //Si estan vacios los campos
        mibinding.editTextNombre.addTextChangedListener {
            habilitar_boton_anadir()
            }
        mibinding.editTextImporte.addTextChangedListener {
            habilitar_boton_anadir()
        }
        mibinding.editTextDate.addTextChangedListener {
            habilitar_boton_anadir()
        }

        //Defino el codifo al pulsar el boton añadir
        mibinding.buttonAnadir.setOnClickListener {
            //Añadir el producto a la lista de la compra_actual
            //Creo un producto
            var mi_producto = Producto_Cesta(mibinding.editTextNombre.text.toString(), mibinding.spinner.selectedItem as TipoProducto, mibinding.editTextImporte.text.toString().toDouble())
            //Añado el producto a la lista
            mi_lista_compra_actual?.let { it.agregar_producto(mi_producto) }
            //Vacio los editText
            mibinding.editTextImporte.setText("")
            mibinding.editTextNombre.setText("")
            //Recalculo el Importe total
            mibinding.textViewImporte.text="IMPORTE TOTAL: ${mi_lista_compra_actual!!.calcularTotal()}"

            Toast.makeText(this, "PRODUCTO AÑADIDO", Toast.LENGTH_SHORT).show()

        }

        //Boton avanzar
        mibinding.buttonAdelante.setOnClickListener {
            //Si no estoy en el final de la lista de productos de esa lista de la compra
            if (indice_producto < mi_lista_compra_actual!!.obtener_productos_cesta().size){
                //Muestro os datos de ese producto
                var producto = mi_lista_compra_actual?.let {
                    it.obtener_productos_cesta().get(indice_producto)
                }
                mibinding.editTextImporte.setText(producto?.precio.toString())
                mibinding.editTextNombre.setText(producto?.nombre.toString())
                mibinding.spinner.setSelection(producto?.tipo?.ordinal ?: 0)

                //Avanzo al siguiente producto
                indice_producto++

                //Habilitar el boton de atras
                mibinding.buttonAtras.isEnabled = indice_producto > 0

            } else {
                //Deshabilitar el boton >
                //He alacanzado el final de la lista
                it.isEnabled = false
            }
        }

        //Boton atras
        mibinding.buttonAtras.setOnClickListener {
            //Si no estoy en el principio de la lista de productos de la lista de la compra actual
            if (indice_producto > 0){
                //Obtengo el producto anterior
                var producto = mi_lista_compra_actual?.let {
                    it.obtener_productos_cesta().get(indice_producto)
                }
                mibinding.editTextImporte.setText(producto?.precio.toString())
                mibinding.editTextNombre.setText(producto?.nombre.toString())
                mibinding.spinner.setSelection(producto?.tipo?.ordinal ?: 0)

                indice_producto--
            } else {
                //Deshabilito el boton de retroceso
                it.isEnabled = false
            }
        }

        //Switch filtro de tipo de producto
        mibinding.switchFiltroTipo.setOnClickListener {
            var lista_productos : MutableList<Producto_Cesta>?
            lista_productos = mutableListOf()
            //Solo filtraré si hay productos que filtrar
            if (mi_lista_compra_actual!!.obtener_productos_cesta().size > 1){
                if (mibinding.switchFiltroTipo.isActivated){
                    //Filtrar los productos
                    lista_productos = mi_lista_compra_actual?.let {
                        it.filtrar_productos { mibinding.spinner.selectedItem as TipoProducto == it.tipo } as MutableList
                    }
                }
                //Actualizar el importe total de la lista de productos
                var importe = lista_productos?.let {
                    it.sumOf { it.precio }
                }
                //Actualizo el TextView que muestra el importe Total
                mibinding.textViewImporte.text="IMPORTE TOTAL: $importe"
            }
        }
    }

    fun habilitar_boton_anadir(){
        if ((!mibinding.editTextNombre.text.isEmpty()) && (!mibinding.editTextImporte.text.isEmpty())
            && (!mibinding.editTextDate.text.isEmpty())){
            //Habilitar el boton añadir producto
            mibinding.buttonAnadir.isEnabled = true
        } else {
            mibinding.buttonAnadir.isEnabled = false
        }
    }
}