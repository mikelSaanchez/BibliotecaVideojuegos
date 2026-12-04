package com.dawes.bibliotecavideojuegos.DAO.impl;

import com.dawes.bibliotecavideojuegos.DAO.interfaz.ISocioDAO;
import com.dawes.bibliotecavideojuegos.DTO.SocioDTO;
import com.dawes.bibliotecavideojuegos.repository.SocioRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class SocioDAO implements ISocioDAO {
    private final SocioRepository socioRepository;

    public SocioDAO(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
    }

    @Override
    public ArrayList<SocioDTO> filtarSocio(String nombre, String apellido, String coreo, Integer activo) {
        return socioRepository.filtarSocio(nombre, apellido, coreo, activo);
    }

    @Override
    public int insertarSocio(SocioDTO socio) {
        return socioRepository.insertar(socio);
    }

    @Override public int insertarSocioConId(SocioDTO socio) { return socioRepository.insertarConId(socio); }

    @Override
    public SocioDTO obtenerSocioPorId(int id) {
        return socioRepository.obtenerSocioPorId(id);
    }

    @Override
    public boolean existeEmail(String email) {
        return socioRepository.existeEmail(email);
    }

    @Override
    public void actualizar(SocioDTO socio) {
        socioRepository.actualizar(socio);
    }

    @Override
    public void borrar(int id) {
        socioRepository.borrar(id);
    }

    @Override
    public int contarPrestamos(int idSocio) {
        return socioRepository.contarPrestamos(idSocio);
    }
}

