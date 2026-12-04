package com.dawes.bibliotecavideojuegos.service;

import com.dawes.bibliotecavideojuegos.DAO.interfaz.ISocioDAO;
import com.dawes.bibliotecavideojuegos.DTO.SocioDTO;
import com.dawes.bibliotecavideojuegos.excepcion.ReglaNegocioExcepcion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class SocioService {
    private final ISocioDAO socioDAO;


    public SocioService(ISocioDAO socioDAO) {
        this.socioDAO = socioDAO;
    }

    public ArrayList<SocioDTO> filtarSocio(String nombre, String apellido, String coreo, Integer activo) {
        return socioDAO.filtarSocio(nombre, apellido, coreo, activo);
    }

    public void insertarSocio(SocioDTO socio) {

        if (socio.getNombre() == null || socio.getNombre().isBlank() || socio.getNombre().length() > 40) {
            throw new ReglaNegocioExcepcion("El nombre es obligatorio y no puede superar los 40 caracteres.");
        }
        if (socio.getApellidos() == null || socio.getApellidos().isBlank() || socio.getApellidos().length() > 80) {
            throw new ReglaNegocioExcepcion("Los apellidos son obligatorios y no pueden superar los 80 caracteres.");
        }
        if (socio.getEmail() == null || socio.getEmail().length() > 100 || !socio.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ReglaNegocioExcepcion("El email no tiene un formato válido.");
        }
        if (socio.getFecha_nacimiento() == null) {
            throw new ReglaNegocioExcepcion("El año del socio es obligatorio.");
        }
        if (socio.getFecha_nacimiento() == null || !socio.getFecha_nacimiento().isBefore(LocalDate.now())) {
            throw new ReglaNegocioExcepcion("La fecha de nacimiento debe ser anterior a hoy.");
        }
        if (socioDAO.existeEmail(socio.getEmail().trim())) {
            throw new ReglaNegocioExcepcion("El email ya está registrado. Introduce otro email.");
        }

        socio.setEmail(socio.getEmail().trim());

        int filasAfectadas = socioDAO.insertarSocio(socio);

        if (filasAfectadas != 1) {
            throw new ReglaNegocioExcepcion("No se ha podido insertar el socio por un error inesperado. Inténtalo de nuevo.");
        }
    }

    public SocioDTO insertarSocioRest(SocioDTO socio) {

        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud es obligatorio.");
        }

        if (socio.getNombre() == null || socio.getNombre().isBlank() || socio.getNombre().length() > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio y no puede superar los 40 caracteres.");
        }
        if (socio.getApellidos() == null || socio.getApellidos().isBlank() || socio.getApellidos().length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los apellidos son obligatorios y no pueden superar los 80 caracteres.");
        }
        if (socio.getEmail() == null || socio.getEmail().length() > 100 || !socio.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El email no tiene un formato válido.");
        }
        if (!socio.getFecha_nacimiento().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de nacimiento debe ser anterior a hoy.");
        }
        if (socioDAO.existeEmail(socio.getEmail().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado. Introduce otro email.");
        }

        socio.setEmail(socio.getEmail().trim());

        int id = socioDAO.insertarSocioConId(socio);
        if (id <= 0) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo insertar el socio.");
        return socioDAO.obtenerSocioPorId(id);
    }

    public SocioDTO actualizar(int id, SocioDTO socio) {
        SocioDTO actual = obtener(id); // 404 si no existe
        if (socio.getNombre() == null || socio.getNombre().isBlank() || socio.getNombre().length() > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio y no puede superar los 40 caracteres.");
        }
        if (socio.getApellidos() == null || socio.getApellidos().isBlank() || socio.getApellidos().length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los apellidos son obligatorios y no pueden superar los 80 caracteres.");
        }
        if (socio.getEmail() == null || socio.getEmail().length() > 100 || !socio.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El email no tiene un formato válido.");
        }
        if (socio.getFecha_nacimiento() == null || !socio.getFecha_nacimiento().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de nacimiento debe ser anterior a hoy.");
        }
        String email = socio.getEmail().trim();
        if (!actual.getEmail().equalsIgnoreCase(email) && socioDAO.existeEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado. Introduce otro email.");
        }
        Integer activo = actual.getAlta();
        if (socio.getAlta() != null) activo = socio.getAlta();
        socioDAO.actualizar(new SocioDTO(id, socio.getNombre().trim(), socio.getApellidos().trim(), email, socio.getFecha_nacimiento(), actual.getFecha_alta(), activo, 0, 0));
        return obtener(id);
    }

    public void borrar(int id) {
        obtener(id); // 404 si no existe
        int prestamos = socioDAO.contarPrestamos(id);
        if (prestamos > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede borrar el socio: tiene " + prestamos + " préstamo(s) registrados. Dalo de baja en su lugar (activo = false)");
        }
        socioDAO.borrar(id);
    }

    public SocioDTO obtener(int id) {
        SocioDTO socio = socioDAO.obtenerSocioPorId(id);
        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el socio con id " + id);
        }
        return socio;
    }
}
