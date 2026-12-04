package com.dawes.bibliotecavideojuegos.controlador.thymeleaf;

import com.dawes.bibliotecavideojuegos.DTO.VideojuegoDTO;
import com.dawes.bibliotecavideojuegos.service.VideojuegoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/videojuegos")
public class VideojuegoController {
    private final VideojuegoService service;

    public VideojuegoController(VideojuegoService service) {
        this.service = service;
    }

    @GetMapping("/listadoVideojuegos")
    public String listado(Model model) {
        cargarListado(model, null, null, null, null, false);
        return "videojuegos/listado";
    }

    @PostMapping("/listadoVideojuegos")
    public String buscar(@RequestParam(required = false) String titulo,
                         @RequestParam(required = false) Integer id_desarrolladora,
                         @RequestParam(required = false) Integer anio_lanzamiento,
                         @RequestParam(required = false) Integer pegi,
                         @RequestParam(required = false) Boolean soloDisponibles,
                         Model model) {
        cargarListado(model, titulo, id_desarrolladora, anio_lanzamiento, pegi, soloDisponibles);
        return "videojuegos/listado";
    }

    @GetMapping("/insertarVideojuego")
    public String formulario(Model model) {
        model.addAttribute("videojuego", new VideojuegoDTO());
        cargarDesplegables(model);
        return "videojuegos/insertar";
    }

    @PostMapping("/insertarVideojuego")
    public String insertar(@ModelAttribute("videojuego") VideojuegoDTO videojuego, Model model) {
        try {
            service.insertarVideojuego(videojuego);
            model.addAttribute("mensaje", "Videojuego " + videojuego.getTitulo() + " insertado correctamente.");
            model.addAttribute("videojuego", new VideojuegoDTO());
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        cargarDesplegables(model);
        return "videojuegos/insertar";
    }

    @GetMapping("/modificarVideojuego")
    public String formularioModificar(Model model) {
        cargarListado(model, null, null, null, null, false);
        return "videojuegos/modificar";
    }

    @PostMapping("/modificarVideojuego")
    public String filtrarModificar(@RequestParam(required = false) String titulo,
                                   @RequestParam(required = false) Integer id_desarrolladora,
                                   @RequestParam(required = false) Integer anio_lanzamiento,
                                   @RequestParam(required = false) Integer pegi,
                                   @RequestParam(required = false) Boolean soloDisponibles,
                                   Model model) {
        cargarListado(model, titulo, id_desarrolladora, anio_lanzamiento, pegi, soloDisponibles);
        return "videojuegos/modificar";
    }

    @PostMapping("/actualizarVideojuego")
    public String actualizar(@RequestParam int id,
                             @RequestParam String titulo,
                             @RequestParam(required = false) Integer anio_lanzamiento,
                             @RequestParam(required = false) Integer pegi,
                             @RequestParam(required = false) Integer id_desarrolladora,
                             Model model) {
        try {
            service.actualizarVideojuego(id, titulo, anio_lanzamiento, pegi, id_desarrolladora);
            model.addAttribute("mensaje", "Videojuego " + id + " modificado correctamente.");
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        cargarListado(model, null, null, null, null, false);
        return "videojuegos/modificar";
    }

    @GetMapping("/borrarVideojuego")
    public String formularioBorrar(Model model) {
        cargarListado(model, null, null, null, null, false);
        return "videojuegos/borrar";
    }

    @PostMapping("/borrarVideojuego")
    public String filtrarBorrar(@RequestParam(required = false) String titulo,
                                @RequestParam(required = false) Integer id_desarrolladora,
                                @RequestParam(required = false) Integer anio_lanzamiento,
                                @RequestParam(required = false) Integer pegi,
                                @RequestParam(required = false) Boolean soloDisponibles,
                                Model model) {
        cargarListado(model, titulo, id_desarrolladora, anio_lanzamiento, pegi, soloDisponibles);
        return "videojuegos/borrar";
    }

    @PostMapping("/eliminarVideojuego")
    public String eliminar(@RequestParam int id, Model model) {
        try {
            service.borrarVideojuego(id);
            model.addAttribute("mensaje", "Videojuego " + id + " borrado correctamente.");
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        cargarListado(model, null, null, null, null, false);
        return "videojuegos/borrar";
    }

    @GetMapping("/VideoJuegosMasPrestados")
    public String masPrestados(Model model) {
        model.addAttribute("listaVideoJuegos", service.VideoJuegosMasPrestados());
        return "videojuegos/masPrestados";
    }

    private void cargarListado(Model model, String titulo, Integer desarrolladora, Integer anio,
                               Integer pegi, Boolean disponibles) {
        cargarDesplegables(model);
        model.addAttribute("listaVideoJuegos", service.filtrarVideojuego(titulo, desarrolladora, anio, pegi, disponibles));
        model.addAttribute("tituloFiltro", titulo);
        model.addAttribute("desarrolladoraFiltro", desarrolladora);
        model.addAttribute("anioFiltro", anio);
        model.addAttribute("pegiFiltro", pegi);
        model.addAttribute("soloDisponiblesFiltro", Boolean.TRUE.equals(disponibles));
    }

    private void cargarDesplegables(Model model) {
        model.addAttribute("desplegableDesarrolladora", service.listarDesarrolladorasApi());
        model.addAttribute("pegi", List.of(3, 7, 12, 16, 18));
    }
}
