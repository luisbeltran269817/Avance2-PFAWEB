package com.example.ProyectoFinalAplicacionesWeb.controller;

import com.example.ProyectoFinalAplicacionesWeb.dto.*;
import com.example.ProyectoFinalAplicacionesWeb.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AdminController {

    @Autowired
    private OrdenService ordenService;

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private IdiomaService idiomaService;

    @Autowired
    private VarianteProductoService varianteProductoService;

    @GetMapping("/admin")
    public String modoAdministrador(Model model) {
        List<VarianteInventarioDTO> inventario = inventarioService.listarInventario();
        model.addAttribute("inventario", inventario);
        model.addAttribute("resumen", inventarioService.calcularResumen(inventario));
        model.addAttribute("pedidos", ordenService.listarPedidos());
        model.addAttribute("resumenPedidos", ordenService.calcularResumen());
        return "modoAdministrador";
    }

    @GetMapping("/admin/nuevo-titulo")
    public String nuevoTitulo() {
        return "seleccionarNuevoTitulo";
    }

    @GetMapping("/admin/productos/nuevo")
    public String nuevoProducto(Model model) {
        ProductoFormDTO form = new ProductoFormDTO();
        form.getImagenes().add(new ImagenProductoDTO());
        model.addAttribute("productoForm", form);
        model.addAttribute("categorias", categoriaService.listarCategorias());
        return "añadirProducto";
    }

    @PostMapping("/admin/productos/agregarImagen")
    public String agregarImagen(@ModelAttribute("productoForm") ProductoFormDTO form, Model model) {
        form.getImagenes().add(new ImagenProductoDTO());
        model.addAttribute("categorias", categoriaService.listarCategorias());
        return "añadirProducto";
    }

    @PostMapping("/admin/productos/guardarProducto")
    public String guardarProducto(@ModelAttribute("productoForm") ProductoFormDTO form, Model model) {
        productoService.guardarProducto(form);
        return "redirect:/admin";
    }

    @GetMapping("/admin/variantes/seleccionar")
    public String seleccionarVarianteProducto(@RequestParam(required = false) String buscar, Model model) {
        List<ProductoDTO> productos = productoService.buscarProductos(buscar);
        model.addAttribute("productos", productos);
        model.addAttribute("buscar", buscar);
        return "seleccionarVarianteProducto";
    }

    @GetMapping("/admin/variantes/nuevo")
    public String crearVarianteProducto(@RequestParam Long productoId, Model model) {
        if (!model.containsAttribute("varianteForm")) {
            VarianteFormDTO form = new VarianteFormDTO();
            form.setProductoId(productoId);
            model.addAttribute("varianteForm", form);
        }
        model.addAttribute("idiomas", idiomaService.listarIdiomas());
        return "añadirVarianteProducto";
    }

    @PostMapping("/admin/variantes/guardarVariante")
    public String guardarVariante(@ModelAttribute("varianteForm") VarianteFormDTO form, RedirectAttributes redirectAttributes) {
        try {
            varianteProductoService.guardarVariante(form);
            return "redirect:/admin";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
            redirectAttributes.addFlashAttribute("varianteForm", form);

            return "redirect:/admin/variantes/nuevo?productoId=" + form.getProductoId();
        }
    }

    @GetMapping("/admin/productos/editar")
    public String editarProducto() {
        return "editarProducto";
    }

    @GetMapping("/admin/stock/{id}")
    public String ajusteStock(@PathVariable Long id, Model model) {
        VarianteInventarioDTO variante = inventarioService.obtenerVariante(id);
        if (variante == null) {
            return "redirect:/admin";
        }
        model.addAttribute("variante", variante);
        return "ajusteStock";
    }

    @PostMapping("/admin/stock/{id}")
    public String guardarAjuste(@PathVariable Long id,
                                @RequestParam("cantidad") int cantidad,
                                @RequestParam("motivo") String motivo,
                                HttpSession session) {
        Long idAdmin = (Long) session.getAttribute("usuario_id");
        boolean registrado = inventarioService.registrarAjuste(id, cantidad, motivo, idAdmin);
        if (!registrado) {
            return "redirect:/admin/stock/" + id + "?error";
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/pedidos/{id}/estado")
    public String cambiarEstado(@PathVariable Long id) {
        ordenService.avanzarEstado(id);
        return "redirect:/admin";
    }

    @GetMapping("/admin/editarCategoria")
    public String editarCategorias(Model model) {
        CategoriasFormDTO form = new CategoriasFormDTO();
        form.setCategorias(categoriaService.listarCategorias());
        model.addAttribute("categoriasForm", form);
        return "editarCategoria";
    }

    @PostMapping("/admin/editarCategoria")
    public String guardarCategorias(@ModelAttribute("categoriasForm") CategoriasFormDTO form,
                                    RedirectAttributes redirectAttributes) {
        try {
            categoriaService.guardarCambios(form);
            redirectAttributes.addFlashAttribute("exito", "Categorías guardadas");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/editarCategoria";
    }

    @PostMapping("/admin/editarCategoria/{id}/eliminar")
    public String eliminarCategoria(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoriaService.eliminarCategoria(id);
            redirectAttributes.addFlashAttribute("exito", "Categoría eliminada");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/editarCategoria";
    }

    @GetMapping("/admin/productos/{id}/editar")
    public String editarProducto(@PathVariable Long id, Model model) {
        ProductoEdicionDTO productoEdicionDTO = productoService.buscarVarianteProductoPorId(id);
        if (productoEdicionDTO == null) {
            return "redirect:/admin";
        }
        model.addAttribute("productoEdicion", productoEdicionDTO);
        model.addAttribute("categorias", categoriaService.listarCategorias());
        return "editarProducto";
    }

    @PostMapping("/admin/productos/{id}/editar")
    public String guardarEdicion(@PathVariable Long id, @ModelAttribute("productoEdicion") ProductoEdicionDTO productoEdicionDTO) {
        productoService.actualizarProducto(id, productoEdicionDTO);
        return "redirect:/admin";
    }

    //cosas para idiomas
    @GetMapping("/admin/editarIdioma")
    public String editarIdioma(Model model) {
        IdiomasFormDTO form = new IdiomasFormDTO();
        form.setIdiomas(idiomaService.listarIdiomas());
        model.addAttribute("idiomasForm", form);
        return "editarIdioma";
    }

    @PostMapping("/admin/editarIdioma")
    public String guardarIdioma(@ModelAttribute("idiomasForm") IdiomasFormDTO form,
                                    RedirectAttributes redirectAttributes) {
        try {
            idiomaService.guardarCambios(form);
            redirectAttributes.addFlashAttribute("exito", "Idiomas guardados");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/editarIdioma";
    }

    @PostMapping("/admin/editarIdioma/{id}/eliminar")
    public String eliminarIdioma(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            idiomaService.eliminarIdioma(id);
            redirectAttributes.addFlashAttribute("exito", "Idioma eliminado");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/editarIdioma";
    }
}

