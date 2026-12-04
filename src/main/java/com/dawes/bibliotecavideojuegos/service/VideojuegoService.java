package com.dawes.bibliotecavideojuegos.service;

import com.dawes.bibliotecavideojuegos.DAO.interfaz.IDesarrolladoraDAO;
import com.dawes.bibliotecavideojuegos.DAO.interfaz.IVideojuegoDAO;
import com.dawes.bibliotecavideojuegos.DTO.DesarrolladoraDTO;
import com.dawes.bibliotecavideojuegos.DTO.VideojuegoDTO;
import com.dawes.bibliotecavideojuegos.excepcion.ReglaNegocioExcepcion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Set;

@Service
public class VideojuegoService {
    private final IVideojuegoDAO videojuegoDAO;
    private final IDesarrolladoraDAO desarrolladoraDAO;
    private static final Set<Integer> edadesPEGI = Set.of(3, 7, 12, 16, 18);

    public VideojuegoService(IVideojuegoDAO videojuegoDAO, IDesarrolladoraDAO desarrolladoraDAO) {
        this.videojuegoDAO = videojuegoDAO;
        this.desarrolladoraDAO = desarrolladoraDAO;
    }


    public ArrayList<VideojuegoDTO> filtrarVideojuego(String titulo, Integer id_desarrolladora, Integer anio_lanzamiento, Integer pegi, Boolean activo) {
        return videojuegoDAO.filtarVideojuego(titulo, id_desarrolladora, anio_lanzamiento, pegi, activo);
    }

    public void insertarVideojuego(VideojuegoDTO videojuego) {

        if (videojuego.getTitulo() == null || videojuego.getTitulo().isBlank() || videojuego.getTitulo().length() > 100) {
            throw new ReglaNegocioExcepcion("El título es obligatorio y no puede superar los 100 caracteres.");
        }
        if (videojuego.getAnio_lanzamiento() == null) {
            throw new ReglaNegocioExcepcion("El año de lanzamiento del videojuego es obligatorio.");
        }
        if (videojuego.getAnio_lanzamiento() < 1950 || videojuego.getAnio_lanzamiento() > LocalDate.now().getYear() + 2) {
            throw new ReglaNegocioExcepcion("El año de lanzamiento debe estar entre 1950 y el año actual + 2.");
        }

        if (!edadesPEGI.contains(videojuego.getPegi())) {
            throw new ReglaNegocioExcepcion("El PEGI debe ser 3, 7, 12, 16 o 18.");
        }
        if (videojuego.getId_desarrolladora() == null || !desarrolladoraDAO.existePorId(videojuego.getId_desarrolladora())) {
            throw new ReglaNegocioExcepcion("La desarrolladora seleccionada no existe.");
        }

        int filasAfectadas = videojuegoDAO.insertarVideojuego(videojuego);

        if (filasAfectadas != 1) {
            throw new ReglaNegocioExcepcion("No se ha podido insertar el videojuego por un error inesperado. Inténtalo de nuevo.");
        }
    }

    public VideojuegoDTO insertarVideojuegoRest(VideojuegoDTO videojuego) {

        if (videojuego == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud es obligatorio.");
        }

        if (videojuegoDAO.obtenerVideojuegoPorId(videojuego.getId()) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un videojuego con id " + videojuego.getId());
        }

        if (videojuego.getTitulo() == null || videojuego.getTitulo().isBlank() || videojuego.getTitulo().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El título es obligatorio y no puede superar los 100 caracteres.");
        }
        if (videojuego.getAnio_lanzamiento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El año de lanzamiento del videojuego es obligatorio.");
        }
        if (videojuego.getAnio_lanzamiento() < 1950 || videojuego.getAnio_lanzamiento() > LocalDate.now().getYear() + 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El año de lanzamiento debe estar entre 1950 y el año actual + 2.");
        }
        if (!edadesPEGI.contains(videojuego.getPegi())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El PEGI debe ser 3, 7, 12, 16 o 18.");
        }

        if (!desarrolladoraDAO.existePorId(videojuego.getId_desarrolladora())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la desarrolladora con id " + videojuego.getId_desarrolladora());
        }

        int id = videojuegoDAO.insertarVideojuegoConId(videojuego);
        if (id <= 0) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo insertar el videojuego.");
        return videojuegoDAO.obtenerVideojuegoPorId(id);
    }

    public ArrayList<VideojuegoDTO> VideoJuegosMasPrestados() {
        return videojuegoDAO.VideoJuegosMasPrestados();
    }

    public VideojuegoDTO buscarVideojuegoPorID(Integer id) {
        VideojuegoDTO videojuego = videojuegoDAO.obtenerVideojuegoPorId(id);
        if (videojuego == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el videojuego con ID: " + id);
        }
        return videojuego;
    }

    public ArrayList<DesarrolladoraDTO> listarDesarrolladorasApi() {
        return desarrolladoraDAO.listarTodas();
    }

    public void actualizarVideojuego(int id, String titulo, Integer anio, Integer pegi, Integer desarrolladora) {
        VideojuegoDTO actual = videojuegoDAO.obtenerVideojuegoPorId(id);
        if (actual == null) throw new ReglaNegocioExcepcion("No existe el videojuego " + id + ".");
        if (titulo == null || titulo.isBlank() || titulo.length() > 100)
            throw new ReglaNegocioExcepcion("El título es obligatorio y no puede superar los 100 caracteres.");
        if (anio == null || anio < 1950 || anio > LocalDate.now().getYear() + 2)
            throw new ReglaNegocioExcepcion("El año de lanzamiento debe estar entre 1950 y el año actual + 2.");
        if (!edadesPEGI.contains(pegi)) throw new ReglaNegocioExcepcion("El PEGI debe ser 3, 7, 12, 16 o 18.");
        if (desarrolladora == null || !desarrolladoraDAO.existePorId(desarrolladora))
            throw new ReglaNegocioExcepcion("La desarrolladora seleccionada no existe.");
        VideojuegoDTO cambio = new VideojuegoDTO(id, titulo.trim(), anio, pegi, desarrolladora, null, false, null, null);
        if (videojuegoDAO.actualizarVideojuego(cambio) != 1)
            throw new ReglaNegocioExcepcion("No se pudo actualizar el videojuego.");
    }

    public void borrarVideojuego(int id) {
        if (videojuegoDAO.obtenerVideojuegoPorId(id) == null)
            throw new ReglaNegocioExcepcion("No existe el videojuego " + id + ".");
        int copias = videojuegoDAO.contarCopias(id);
        if (copias > 0)
            throw new ReglaNegocioExcepcion("No se puede borrar el videojuego: tiene " + copias + " copia(s) registradas.");
        videojuegoDAO.borrarVideojuego(id);
    }

}
