package com.dawes.bibliotecavideojuegos.service;


import com.dawes.bibliotecavideojuegos.DAO.interfaz.ISocioDAO;
import com.dawes.bibliotecavideojuegos.DAO.interfaz.IValoracionDAO;
import com.dawes.bibliotecavideojuegos.DAO.interfaz.IVideojuegoDAO;
import com.dawes.bibliotecavideojuegos.DTO.SocioDTO;
import com.dawes.bibliotecavideojuegos.DTO.ValoracionDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class ValoracionesService {
    private final IValoracionDAO valoracionesDAO;
    private final ISocioDAO socioDAO;
    private final IVideojuegoDAO videojuegoDAO;

    public ValoracionesService(IValoracionDAO valoracionesDAO, ISocioDAO socioDAO, IVideojuegoDAO videojuegoDAO) {
        this.valoracionesDAO = valoracionesDAO;
        this.socioDAO = socioDAO;
        this.videojuegoDAO = videojuegoDAO;
    }


    public ValoracionDTO registrarValoracionRest(ValoracionDTO valoracion) {
        if (valoracion == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud es obligatorio.");
        }
        SocioDTO socio = socioDAO.obtenerSocioPorId(valoracion.getIdSocio());
        if(socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Socio no encontrado");
        }
        if(videojuegoDAO.obtenerVideojuegoPorId(valoracion.getIdVideojuego()) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado");
        }
        if(valoracion.getPuntuacion() < 1 || valoracion.getPuntuacion() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Puntuacion no . Entre 1-5");
        }
        if(socio.getAlta() == null || socio.getAlta() != 1){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "El Socio tiene que estar activo");
        }
        if(!valoracionesDAO.haDevueltoVideojuego(valoracion.getIdSocio(), valoracion.getIdVideojuego())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "No ha devuelto una copia de ese juego");
        }
        if(valoracionesDAO.existeValoracion(valoracion.getIdSocio(), valoracion.getIdVideojuego())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Valoracion existente");
        }

        valoracion.setFecha(LocalDate.now());
        int id = valoracionesDAO.insertar(valoracion);
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar la valoración.");
        }
        ValoracionDTO creada = valoracionesDAO.buscarPorId(id);
        if (creada == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "La valoración se guardó, pero no se pudo recuperar.");
        }
        return creada;
    }

    public ArrayList<ValoracionDTO> buscarValoraciones(Integer idVideojuego, Integer idSocio, Integer puntuacionMinima) {
        return valoracionesDAO.buscar(idVideojuego, idSocio, puntuacionMinima);
    }

    public void borrarValoracionRest(int id) {
        if(valoracionesDAO.buscarPorId(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Valoracion no encontrada");
        }
        valoracionesDAO.borrar(id);
    }
}
