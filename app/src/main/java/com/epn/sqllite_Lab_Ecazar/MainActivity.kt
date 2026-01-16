package com.epn.sqllite_Lab_Ecazar

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dbHandler: DatabaseHelper
    private lateinit var adapter: UsuarioAdapter
    private lateinit var listView: ListView
    private lateinit var btnGuardar: Button
    private lateinit var etNombres: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etCedula: EditText

    private var listaUsuarios: ArrayList<Usuario> = ArrayList()

    // Variable para saber si estamos editando (null = creando nuevo)
    private var usuarioSeleccionado: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar vistas
        etNombres = findViewById(R.id.etNombres)
        etApellidos = findViewById(R.id.etApellidos)
        etCedula = findViewById(R.id.etCedula)
        btnGuardar = findViewById(R.id.btnGuardar)
        listView = findViewById(R.id.listViewUsuarios)

        dbHandler = DatabaseHelper(this)

        adapter = UsuarioAdapter(this, listaUsuarios) { usuarioAborrar ->
            eliminarUsuario(usuarioAborrar)
        }
        listView.adapter = adapter

        cargarUsuarios()

        listView.setOnItemClickListener { _, _, position, _ ->
            // 1. Obtenemos el usuario clickeado
            usuarioSeleccionado = listaUsuarios[position]

            // 2. Llenamos los campos
            etNombres.setText(usuarioSeleccionado?.nombres)
            etApellidos.setText(usuarioSeleccionado?.apellidos)
            etCedula.setText(usuarioSeleccionado?.cedula)

            // 3. Cambiamos el texto del botón para dar feedback visual
            btnGuardar.text = "Actualizar Registro"
        }

        // Botón Guardar
        btnGuardar.setOnClickListener {
            val nom = etNombres.text.toString()
            val ape = etApellidos.text.toString()
            val ced = etCedula.text.toString()

            if (nom.isNotEmpty() && ape.isNotEmpty() && ced.isNotEmpty()) {
                if (usuarioSeleccionado == null) {
                    // MODO INSERTAR
                    if (ced.length == 10){
                        val status = dbHandler.addUsuario(Usuario(nombres = nom, apellidos = ape, cedula = ced))
                        if (status > -1) {
                            Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show()
                            etNombres.text.clear()
                            etApellidos.text.clear()
                            etCedula.text.clear()
                            cargarUsuarios() // Refrescar la lista
                        } else {
                            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, "La cédula debe tener 10 dígitos numéricos", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    // MODO ACTUALIZAR (Editar existente)
                    usuarioSeleccionado?.apply {
                        nombres = nom
                        apellidos = ape
                        cedula = ced
                    }

                    if (ced.length == 10){
                        val status = dbHandler.updateUsuario(usuarioSeleccionado!!)
                        if (status > 0) {
                            Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show()
                            etNombres.text.clear()
                            etApellidos.text.clear()
                            etCedula.text.clear()
                            cargarUsuarios() // Refrescar la lista
                        } else {
                            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, "La cédula debe tener 10 dígitos numéricos", Toast.LENGTH_SHORT).show()
                    }

                    // Volvemos al modo "Crear Nuevo"
                    usuarioSeleccionado = null
                }
                limpiarCampos()
                cargarUsuarios()

            } else {
                Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarUsuarios() {
        listaUsuarios = dbHandler.getAllUsuarios()
        adapter.actualizarLista(listaUsuarios)
    }

    private fun eliminarUsuario(usuario: Usuario) {
        val result = dbHandler.deleteUsuario(usuario.id)
        if (result > 0) {
            Toast.makeText(this, "Eliminado correctamente", Toast.LENGTH_SHORT).show()
            cargarUsuarios() // Actualizar UI y DB
        } else {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun limpiarCampos() {
        etNombres.text.clear()
        etApellidos.text.clear()
        etCedula.text.clear()
        // Asegurarnos de resetear el botón si cancelamos o terminamos
        if(usuarioSeleccionado == null) btnGuardar.text = "Guardar Registro"
    }
}