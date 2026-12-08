package com.example.ProyectoFinalAplicacionesWeb.repository;

import com.example.ProyectoFinalAplicacionesWeb.model.VarianteProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VarianteProductoRepository extends JpaRepository<VarianteProducto, Long> {
    //consulta join para saber si un idioma esta asignado a varianteProducto
    @Query("SELECT COUNT(v) FROM VarianteProducto v JOIN v.idiomas i WHERE i.id = :idiomaId")
    long contarPorIdioma(@Param("idiomaId") Long idiomaId);
}
