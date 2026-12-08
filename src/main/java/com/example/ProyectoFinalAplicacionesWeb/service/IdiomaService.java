package com.example.ProyectoFinalAplicacionesWeb.service;

import com.example.ProyectoFinalAplicacionesWeb.dto.CategoriaDTO;
import com.example.ProyectoFinalAplicacionesWeb.dto.IdiomaDTO;
import com.example.ProyectoFinalAplicacionesWeb.dto.IdiomasFormDTO;
import com.example.ProyectoFinalAplicacionesWeb.model.Categoria;
import com.example.ProyectoFinalAplicacionesWeb.model.Idioma;
import com.example.ProyectoFinalAplicacionesWeb.repository.IdiomaRepository;
import com.example.ProyectoFinalAplicacionesWeb.repository.VarianteProductoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class IdiomaService {

    @Autowired
    IdiomaRepository idiomaRepository;

    @Autowired
    private VarianteProductoRepository varianteProductoRepository;

    /**
     * metodo para listar todos los idiomas de la DB como DTO
     * @return
     */
    public List<IdiomaDTO> listarIdiomas(){
        return idiomaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public void guardarCambios(IdiomasFormDTO form) {
        List<Idioma> idiomas = new ArrayList<>(idiomaRepository.findAll());
        Map<Long, Idioma> porId = idiomas.stream()
                .collect(Collectors.toMap(Idioma::getId, Function.identity()));

        for (IdiomaDTO dto : form.getIdiomas()) {
            Idioma idioma = porId.get(dto.getId());
            if (idioma == null) {
                throw new IllegalArgumentException("Uno de los idiomas ya no existe, recargue la página");
            }
            idioma.setNombre(limpiarNombre(dto.getNombre()));
        }

        //la tarjeta de nuevo idioma solo cuenta si se escribio un nombre
        Idioma nuevo = null;
        IdiomaDTO dtoNuevo = form.getNueva();
        if (dtoNuevo != null && dtoNuevo.getNombre() != null && !dtoNuevo.getNombre().isBlank()) {
            nuevo = Idioma.builder()
                    .nombre(limpiarNombre(dtoNuevo.getNombre()))
                    .build();
            idiomas.add(nuevo);
        }

        //se valida con los nombres ya finales (cambios y nuevo incluidos)
        validarNombresUnicos(idiomas);

        if (nuevo != null) {
            idiomaRepository.save(nuevo);
        }
        //los idiomas editados se guardan solos al terminar la transaccion
    }

    @Transactional
    public void eliminarIdioma(Long id){
        Idioma idioma = idiomaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ese idioma no existe"));
        long cantidad = varianteProductoRepository.contarPorIdioma(id);
        if (cantidad > 0) {
            throw new IllegalArgumentException("No se puede eliminar \"" + idioma.getNombre()
                    + "\" porque esta asignado a " + cantidad + " variante(s) ");
        }

        idiomaRepository.delete(idioma);
    }

    //auxiliar par convertir a dto
    private IdiomaDTO convertirADTO(Idioma idioma) {
        IdiomaDTO dto = new IdiomaDTO();
        dto.setId(idioma.getId());
        dto.setNombre(idioma.getNombre());
        return dto;
    }

    private String limpiarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del idioma no puede estar vacio");
        }
        String limpio = nombre.trim();
        return limpio;
    }

    private void validarNombresUnicos(List<Idioma> idiomas) {
        Set<String> vistos = new HashSet<>();
        for (Idioma idioma : idiomas) {
            if (!vistos.add(idioma.getNombre().toLowerCase())) {
                throw new IllegalArgumentException("Ya existe un idioma llamado \"" + idioma.getNombre() + "\"");
            }
        }
    }
}
