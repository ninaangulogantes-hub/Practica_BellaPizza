package com.example.bellapizza.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedidos {
    private int id;
    private int id_usuario;
    private int id_pizza;
    private String fecha;
    private int cantidad;

}
