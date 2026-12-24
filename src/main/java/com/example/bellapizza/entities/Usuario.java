package com.example.bellapizza.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class Usuario {
    //  Atributos
    private int id;
    private String nombre;
    private String usuario;
    private String email;
    private String password;
    private String tipo;
    private boolean activo;

    // constructor para registro (sin id, lo asigna la BD)
    public Usuario(String nombre, String usuario, String email, String password, String tipo, boolean activo) {
        this.nombre = nombre;
        this.usuario = usuario;
        this.email = email;
        this.password = password;
        this.tipo = tipo;
        this.activo = activo;
    }

// Constructor para dar de baja con ID.
    public Usuario(int id, String nombre, String usuario, String email, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.usuario = usuario;
        this.email = email;
        this.activo = activo;
    }


}
