package com.dawes.bibliotecavideojuegos.DAO.impl;

import com.dawes.bibliotecavideojuegos.DAO.interfaz.IVideojuegoDAO;
import com.dawes.bibliotecavideojuegos.DTO.VideojuegoDTO;
import com.dawes.bibliotecavideojuegos.repository.VideojuegoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
@Repository
public class VideojuegoDAO implements IVideojuegoDAO {
private final VideojuegoRepository videojuegoRepository;

    public VideojuegoDAO(VideojuegoRepository videojuegoRepository) {
        this.videojuegoRepository = videojuegoRepository;
    }

    @Override
    public ArrayList<VideojuegoDTO> filtarVideojuego(String titulo, Integer id_desarrolladora, Integer anio_lanzamiento, Integer pegi, Boolean activo) {
        return videojuegoRepository.filtarVideojuego(titulo, id_desarrolladora, anio_lanzamiento, pegi, activo);
    }
    @Override
    public int insertarVideojuego(VideojuegoDTO videojuego) {
        return videojuegoRepository.insertar(videojuego);
    }
    @Override public int insertarVideojuegoConId(VideojuegoDTO videojuego) { return videojuegoRepository.insertarConId(videojuego); }

    public ArrayList<VideojuegoDTO> VideoJuegosMasPrestados() {
        return videojuegoRepository.VideoJuegosMasPrestados();
    }
    @Override
    public VideojuegoDTO obtenerVideojuegoPorId(Integer id) {
        return videojuegoRepository.obtenerVideojuegoPorId(id);
    }

    @Override public int actualizarVideojuego(VideojuegoDTO videojuego) { return videojuegoRepository.actualizar(videojuego); }
    @Override public int borrarVideojuego(Integer id) { return videojuegoRepository.borrar(id); }
    @Override public int contarCopias(Integer id) { return videojuegoRepository.contarCopias(id); }
}
