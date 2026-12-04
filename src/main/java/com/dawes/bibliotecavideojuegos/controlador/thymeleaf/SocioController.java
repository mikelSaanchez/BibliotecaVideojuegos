package com.dawes.bibliotecavideojuegos.controlador.thymeleaf;

import com.dawes.bibliotecavideojuegos.DTO.SocioDTO;
import com.dawes.bibliotecavideojuegos.service.SocioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/socios")
public class SocioController {
    private final SocioService service;

    public SocioController(SocioService service) {
        this.service = service;
    }

    @GetMapping("/listadoSocios")
    public String listado(Model model) {
        cargar(model, null, null, null, null);
        return "socios/listado";
    }

    @PostMapping("/listadoSocios")
    public String buscar(@RequestParam(required = false) String nombre,
                         @RequestParam(required = false) String apellido,
                         @RequestParam(required = false) String correo,
                         @RequestParam(required = false) Integer activo,
                         Model model) {
        cargar(model, nombre, apellido, correo, activo);
        return "socios/listado";
    }

    @GetMapping("/insertarSocio")
    public String formulario(Model model) {
        model.addAttribute("socio", new SocioDTO());
        return "socios/insertar";
    }

    @PostMapping("/insertarSocio")
    public String insertar(@ModelAttribute("socio") SocioDTO socio, Model model) {
        try {
            service.insertarSocio(socio);
            model.addAttribute("mensaje", "Socio " + socio.getNombre() + " insertado correctamente.");
            model.addAttribute("socio", new SocioDTO());
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "socios/insertar";
    }

    @GetMapping("/modificarSocio")
    public String modificar(Model model) {
        cargar(model, null, null, null, null);
        return "socios/modificar";
    }

    @PostMapping("/modificarSocio")
    public String filtrarModificacion(@RequestParam(required = false) String nombre,
                                      @RequestParam(required = false) String apellido,
                                      @RequestParam(required = false) String correo,
                                      @RequestParam(required = false) Integer activo,
                                      Model model) {
        cargar(model, nombre, apellido, correo, activo);
        return "socios/modificar";
    }

    @PostMapping("/actualizarSocio")
    public String actualizar(@RequestParam int id,
                             @RequestParam String nombre,
                             @RequestParam String apellidos,
                             @RequestParam String email,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_nacimiento,
                             @RequestParam(required = false) Integer activo,
                             Model model) {
        try {
            SocioDTO socio = new SocioDTO(id, nombre, apellidos, email, null, fecha_nacimiento, activo, 0, 0);
            service.actualizar(id, socio);
            model.addAttribute("mensaje", "Socio " + id + " modificado correctamente.");
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        cargar(model, null, null, null, null);
        return "socios/modificar";
    }

    @GetMapping("/borrarSocio")
    public String borrar(Model model) {
        cargar(model, null, null, null, null);
        return "socios/borrar";
    }

    @PostMapping("/borrarSocio")
    public String filtrarBorrado(@RequestParam(required = false) String nombre,
                                 @RequestParam(required = false) String apellido,
                                 @RequestParam(required = false) String correo,
                                 @RequestParam(required = false) Integer activo,
                                 Model model) {
        cargar(model, nombre, apellido, correo, activo);
        return "socios/borrar";
    }

    @PostMapping("/eliminarSocio")
    public String eliminar(@RequestParam int id, Model model) {
        try {
            service.borrar(id);
            model.addAttribute("mensaje", "Socio " + id + " borrado correctamente.");
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        cargar(model, null, null, null, null);
        return "socios/borrar";
    }

    private void cargar(Model model, String nombre, String apellido, String correo, Integer activo) {
        model.addAttribute("listadoSocios", service.filtarSocio(nombre, apellido, correo, activo));
    }
}
