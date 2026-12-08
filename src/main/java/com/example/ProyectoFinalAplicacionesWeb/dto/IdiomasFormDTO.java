package com.example.ProyectoFinalAplicacionesWeb.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdiomasFormDTO {
    //los idiomas que ya existen, cada uno con su tarjeta
    private List<IdiomaDTO> idiomas = new ArrayList<>();

    //datos de la tarjeta "añadir nuevo idioma", se ignora si el nombre viene vacio
    private IdiomaDTO nueva = new IdiomaDTO();
}
