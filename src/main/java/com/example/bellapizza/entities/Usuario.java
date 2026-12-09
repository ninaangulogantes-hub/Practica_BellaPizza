package com.example.bellapizza.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class Usuario {
//  Atributo
    private String nombre;
    private String usuario;
    private String email;
    private String password;
    private String tipo;
    private boolean activo;
}
