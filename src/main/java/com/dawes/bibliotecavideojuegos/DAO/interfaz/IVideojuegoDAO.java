package com.dawes.bibliotecavideojuegos.DAO.interfaz;

import com.dawes.bibliotecavideojuegos.DTO.VideojuegoDTO;

import java.util.ArrayList;

public interface IVideojuegoDAO {

    ArrayList<VideojuegoDTO> filtarVideojuego(String titulo, Integer id_desarrolladora, Integer anio_lanzamiento, Integer pegi, Boolean activo);
    int insertarVideojuego (VideojuegoDTO videojuego);
    int insertarVideojuegoConId(VideojuegoDTO videojuego);
    ArrayList<VideojuegoDTO> VideoJuegosMasPrestados();
    VideojuegoDTO obtenerVideojuegoPorId(Integer id);
    int actualizarVideojuego(VideojuegoDTO videojuego);
    int borrarVideojuego(Integer id);
    int contarCopias(Integer id);
}
