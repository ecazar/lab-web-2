package com.epn.sqllite_Lab_Ecazar

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView

// Recibimos el contexto, la lista de datos y una función "callback" para cuando se pulse borrar
class UsuarioAdapter(
    private val context: Context,
    private var listaUsuarios: ArrayList<Usuario>,
    private val onDeleteClick: (Usuario) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = listaUsuarios.size
    override fun getItem(position: Int): Any = listaUsuarios[position]
    override fun getItemId(position: Int): Long = listaUsuarios[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_usuario, parent, false)

        val usuario = listaUsuarios[position]

        val tvNombre = view.findViewById<TextView>(R.id.tvNombreCompleto)
        val tvCedula = view.findViewById<TextView>(R.id.tvCedula)
        val btnEliminar = view.findViewById<Button>(R.id.btnEliminarItem)

        tvNombre.text = "${usuario.nombres} ${usuario.apellidos}"
        tvCedula.text = "C.I: ${usuario.cedula}"

        // Aquí configuramos el clic del botón eliminar
        btnEliminar.setOnClickListener {
            onDeleteClick(usuario) // Llamamos a la función que definiremos en el MainActivity
        }

        return view
    }

    // Método auxiliar para refrescar la lista
    fun actualizarLista(nuevaLista: ArrayList<Usuario>) {
        listaUsuarios = nuevaLista
        notifyDataSetChanged()
    }
}