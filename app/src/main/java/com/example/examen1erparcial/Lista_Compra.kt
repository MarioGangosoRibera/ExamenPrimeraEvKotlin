package com.example.examen1erparcial

import java.util.Date

class Lista_Compra(var fecha: Date) : Calculable {
    //Inicializo el arrayList
    private val productos_cesta = mutableListOf<Producto_Cesta>()

    //Calcula el total de la cesta
    override fun calcularTotal(): Double {
        var importe_total: Double = 0.0
        productos_cesta.forEach { importe_total+= it.precio }
        return importe_total
    }

    // Funcion agregar producto, agrega un producto a la cesta
    fun agregar_producto(p: Producto_Cesta){
        productos_cesta.add(p)
    }

    //Funcion para obtener la cesta de la compra
    //Retorna una lista no modificable para proteger la lista
    fun obtener_productos_cesta()= productos_cesta.toList()

    //Funcion que sirve para filtrar productos
    fun filtrar_productos(filtro:(p: Producto_Cesta)-> Boolean): List<Producto_Cesta>{

        val lista_resultado = mutableListOf<Producto_Cesta>()

        //Recorro la lista de productos de la cesta
        //y compruebo por la funcion filtro si ese producto
        //se va a añadir a la lista resultado
        for (producto in productos_cesta){
            if (filtro(producto)==true){ //El producto cumple el criterio del filtro
                //Lo añado a una lista resultados
                lista_resultado.add(producto)
            }
        }
        return lista_resultado.toList()
    }
}