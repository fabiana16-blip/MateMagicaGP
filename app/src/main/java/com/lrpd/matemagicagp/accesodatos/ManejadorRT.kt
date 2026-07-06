package com.lrpd.matemagicagp.accesodatos

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.lrpd.matemagicagp.modelo.Usuario
import com.lrpd.matemagicagp.modelo.Logro

class ManejadorRT {
    companion object {
        private val dbUsuarios = FirebaseDatabase.getInstance()
            .reference.child("usuarios")
        private val dbLogros = FirebaseDatabase.getInstance()
            .reference.child("logros")

        fun registrarUsuario(usuario: Usuario, onExito: () -> Unit,
                             onFalla: (String) -> Unit
        ) {
            dbUsuarios.child(usuario.dni).get().addOnSuccessListener {
                snapshotDni ->
                if (snapshotDni.exists()) {
                    onFalla("El DNI ya se encuentra registrado.")
                } else {
                    dbUsuarios.orderByChild("usuario").equalTo(usuario.usuario).get()
                        .addOnSuccessListener { snapshotUser ->
                            if (snapshotUser.exists()) {
                                onFalla("El nombre de usuario '${usuario.usuario}' " +
                                        "ya está en uso.")
                            } else {
                                dbUsuarios.child(usuario.dni).setValue(usuario)
                                    .addOnSuccessListener { onExito() }
                                    .addOnFailureListener { onFalla(it.message ?:
                                    "Error desconocido") }
                            }
                        }.addOnFailureListener {
                            onFalla("Error al verificar disponibilidad de usuario")
                        }
                }
            }.addOnFailureListener {
                onFalla(it.message ?: "Error al verificar DNI")
            }
        }

        fun guardarLogro(logro: Logro, onExito: () -> Unit = {},
                         onFalla: (String) -> Unit = {}
        ) {
            val key = dbLogros.push().key ?: return
            val logroConId = logro.copy(id = key)
            dbLogros.child(key).setValue(logroConId)
                .addOnSuccessListener { onExito() }
                .addOnFailureListener { onFalla(it.message ?: "Error desconocido") }
        }

        fun obtenerLogrosEstudiante(idEstudiante: String, resultado: (List<Logro>) -> Unit
        ) {
            dbLogros.orderByChild("idEstudiante").equalTo(idEstudiante)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Logro>()
                        for (snap in snapshot.children) {
                            val logro = snap.getValue(Logro::class.java)
                            if (logro != null) {
                                lista.add(logro) }
                        }
                        resultado(lista)
                    }
                    override fun onCancelled(error: DatabaseError) {
                        resultado(emptyList())
                    }
                })
        }

        fun obtenerMisEstudiantes(idDocente: String, resultado: (List<Usuario>) -> Unit
        ) {
            dbUsuarios.orderByChild("idDocente").equalTo(idDocente)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Usuario>()
                        for (snap in snapshot.children) {
                            val user = snap.getValue(Usuario::class.java)
                            if (user != null && user.rol == "Estudiante") { lista.add(user) }
                        }
                        resultado(lista)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        resultado(emptyList())
                    }
                })
        }

        fun validarUsuario(userInput: String, resultado: (Usuario?, String?) -> Unit
        ) {
            dbUsuarios.orderByChild("usuario").equalTo(userInput)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (!snapshot.exists()) {
                            resultado(null, "Usuario no encontrado.")
                        } else { 
                            var usuarioEncontrado: Usuario? = null
                            for (usuarioSnap in snapshot.children) {
                                usuarioEncontrado = usuarioSnap.getValue(Usuario::class.java)
                                break
                            }
                            resultado(usuarioEncontrado, null) 
                        }
                    }
                    override fun onCancelled(error: DatabaseError) {
                        resultado(null, "Error de red: ${error.message}")
                    }
                })
        }

        fun obtenerTodosLosLogros(resultado: (List<Logro>) -> Unit) {
            dbLogros.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val lista = mutableListOf<Logro>()
                    for (child in snapshot.children) {
                        child.getValue(Logro::class.java)?.let { lista.add(it) }
                    }
                    resultado(lista)
                }
                override fun onCancelled(error: DatabaseError) {
                    resultado(emptyList())
                }
            })
        }

        fun eliminarEstudiante(dni: String, usuario: String, onExito: () -> Unit, onFalla: (String) -> Unit) {
            dbUsuarios.child(dni).removeValue()
                .addOnSuccessListener {
                    dbLogros.orderByChild("idEstudiante").equalTo(usuario)
                        .addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                for (snap in snapshot.children) {
                                    snap.ref.removeValue()
                                }
                                onExito()
                            }
                            override fun onCancelled(error: DatabaseError) {
                                onExito()
                            }
                        })
                }
                .addOnFailureListener { onFalla(it.message ?: "Error al eliminar") }
        }
    }
}
