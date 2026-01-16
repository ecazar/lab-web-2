package com.epn.sqllite_Lab_Ecazar

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "LaboratorioDB", null, 1) {

    override fun onCreate(db: SQLiteDatabase?) {
        // Creamos la tabla con un ID autoincremental para poder borrar fácilmente
        val createTable = "CREATE TABLE usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, nombres TEXT, apellidos TEXT, cedula TEXT)"
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }

    // Método para insertar
    fun addUsuario(usuario: Usuario): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("nombres", usuario.nombres)
            put("apellidos", usuario.apellidos)
            put("cedula", usuario.cedula)
        }
        val success = db.insert("usuarios", null, values)
        db.close()
        return success
    }

    // Método para leer todos
    fun getAllUsuarios(): ArrayList<Usuario> {
        val lista = ArrayList<Usuario>()
        val db = this.readableDatabase
        val selectQuery = "SELECT * FROM usuarios"
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val nom = cursor.getString(cursor.getColumnIndexOrThrow("nombres"))
                val ape = cursor.getString(cursor.getColumnIndexOrThrow("apellidos"))
                val ced = cursor.getString(cursor.getColumnIndexOrThrow("cedula"))
                lista.add(Usuario(id, nom, ape, ced))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    // Método para eliminar
    fun deleteUsuario(id: Int): Int {
        val db = this.writableDatabase
        val result = db.delete("usuarios", "id=?", arrayOf(id.toString()))
        db.close()
        return result
    }

    fun updateUsuario(usuario: Usuario): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("nombres", usuario.nombres)
            put("apellidos", usuario.apellidos)
            put("cedula", usuario.cedula)
        }
        // Actualizamos la fila donde el ID coincida
        val result = db.update("usuarios", values, "id=?", arrayOf(usuario.id.toString()))
        db.close()
        return result
    }
}