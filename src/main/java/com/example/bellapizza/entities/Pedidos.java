package com.example.bellapizza.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedidos {
    private int id;
    private String fecha;
    private String pizza;
    private String precio;
    private String estado;

}
