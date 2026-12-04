package com.dawes.bibliotecavideojuegos.repository;

import com.dawes.bibliotecavideojuegos.DTO.VideojuegoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Repository
public class VideojuegoRepository {
    private static final Logger logger = LoggerFactory.getLogger(VideojuegoRepository.class);
    private final DataSource dataSource;

    public VideojuegoRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public ArrayList<VideojuegoDTO> filtarVideojuego(String titulo, Integer id_desarrolladora, Integer anio_lanzamiento, Integer pegi, Boolean copias_disponibles) {
        StringBuilder sql = new StringBuilder("SELECT id, titulo, id_desarrolladora, desarrolladora, anio_lanzamiento,pegi, copias_totales,copias_disponibles FROM biblioteca.v_videojuegos_detalle WHERE 1=1");

        ArrayList<Object> parametros = new ArrayList<>();

        if (titulo != null && !titulo.isBlank()) {
            sql.append(" AND titulo LIKE ?");
            parametros.add("%" + titulo + "%");
        }
        if (id_desarrolladora != null) {
            sql.append(" AND id_desarrolladora = ?");
            parametros.add(id_desarrolladora);
        }
        if (anio_lanzamiento != null) {
            sql.append(" AND anio_lanzamiento >= ?");
            parametros.add(anio_lanzamiento);
        }
        if (pegi != null) {
            sql.append(" AND pegi <= ?");
            parametros.add(pegi);
        }
        if (Boolean.TRUE.equals(copias_disponibles)) {
            sql.append(" AND copias_disponibles > 0");
        }
        ArrayList<VideojuegoDTO> listaVideojuego = new ArrayList<>();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                listaVideojuego.add(mapearVideojuego(rs));
            }
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al filtrar videojuego", e);
            cerrarConexion(connection);
            throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("Error al buscar videojuegos", e);
        }
        return listaVideojuego;
    }
    public int insertar(VideojuegoDTO videojuego){
        String sql = "INSERT INTO videojuegos (titulo, anio_lanzamiento,pegi, id_desarrolladora) VALUES (?, ?, ?, ?);";
        Connection connection = null;
        int filasAfectadas = 0;
        try {
            connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, videojuego.getTitulo());
            ps.setInt(2, videojuego.getAnio_lanzamiento());
            ps.setInt(3, videojuego.getPegi());
            ps.setInt(4, videojuego.getId_desarrolladora());

            filasAfectadas = ps.executeUpdate();

        } catch (SQLException e) {
            logger.info("Error al insertar el videojuego {}", videojuego.getId(), e);
            cerrarConexion(connection);
            throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("Error al insertar el videojuego", e);
        }
        return filasAfectadas;
    }

    public int insertarConId(VideojuegoDTO videojuego) {
        String sql="INSERT INTO videojuegos (titulo, anio_lanzamiento, pegi, id_desarrolladora) VALUES (?, ?, ?, ?)";
        try (Connection con=dataSource.getConnection(); PreparedStatement ps=con.prepareStatement(sql,java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,videojuego.getTitulo().trim()); ps.setInt(2,videojuego.getAnio_lanzamiento()); ps.setInt(3,videojuego.getPegi()); ps.setInt(4,videojuego.getId_desarrolladora());
            if(ps.executeUpdate()!=1) return 0;
            try(ResultSet keys=ps.getGeneratedKeys()) { return keys.next()?keys.getInt(1):0; }
        } catch(SQLException e) { logger.error("Error al insertar videojuego",e); throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("No se pudo insertar el videojuego",e); }
    }

    public ArrayList<VideojuegoDTO> VideoJuegosMasPrestados() {
        StringBuilder sql = new StringBuilder("select v.id,v.titulo, count(v.id) AS prestamosTotales\n" +
                "from videojuegos v\n" +
                "join copias c\n" +
                "on v.id = c.id_videojuego\n" +
                "join prestamos p\n" +
                "on c.id = p.id_copia\n" +
                "group by v.id, v.titulo \n" +
                "order by prestamosTotales DESC, v.titulo ASC\n" +
                "limit 5;");


        ArrayList<VideojuegoDTO> listaVideojuego = new ArrayList<>();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql.toString());

            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                listaVideojuego.add(mapearVideojuegoPrestado(rs));
            }
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al filtrar videojuego", e);
            cerrarConexion(connection);
            throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("Error al consultar videojuegos más prestados", e);
        }
        return listaVideojuego;
    }
    public VideojuegoDTO obtenerVideojuegoPorId(Integer id) {
        String sql = "select * from v_videojuegos_detalle where id = ?;";
        VideojuegoDTO videojuego = null;
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                videojuego = mapearVideojuego(rs);
            }
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al obtener alumno por {}", id, e);
            cerrarConexion(connection);
            throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("Error al obtener el videojuego", e);
        }
        return videojuego;
    }

    public int actualizar(VideojuegoDTO videojuego) {
        String sql = "UPDATE videojuegos SET titulo=?, anio_lanzamiento=?, pegi=?, id_desarrolladora=? WHERE id=?";
        try (Connection con=dataSource.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1, videojuego.getTitulo()); ps.setInt(2, videojuego.getAnio_lanzamiento());
            ps.setInt(3, videojuego.getPegi()); ps.setInt(4, videojuego.getId_desarrolladora()); ps.setInt(5, videojuego.getId());
            return ps.executeUpdate();
        } catch (SQLException e) { logger.error("Error al actualizar el videojuego {}",videojuego.getId(),e); throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("No se pudo actualizar el videojuego",e); }
    }

    public int borrar(Integer id) {
        String sql = "DELETE FROM videojuegos WHERE id=?";
        try (Connection con=dataSource.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setInt(1,id); return ps.executeUpdate();
        } catch (SQLException e) { logger.error("Error al borrar el videojuego {}",id,e); throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("No se pudo borrar el videojuego (comprueba si tiene copias o préstamos asociados)",e); }
    }

    public int contarCopias(Integer id) {
        String sql="SELECT COUNT(*) FROM copias WHERE id_videojuego=?";
        try (Connection con=dataSource.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()) { return rs.next()?rs.getInt(1):0; }
        } catch(SQLException e) { logger.error("Error al contar copias del videojuego {}",id,e); throw new com.dawes.bibliotecavideojuegos.excepcion.AccesoDatosException("No se pudieron consultar las copias del videojuego",e); }
    }

    private VideojuegoDTO mapearVideojuego(ResultSet rs) throws SQLException {
        VideojuegoDTO videojuego = new VideojuegoDTO(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("desarrolladora"),
                rs.getInt("anio_lanzamiento"),
                rs.getInt("pegi"),
                rs.getInt("copias_totales"),
                rs.getInt("copias_disponibles")
        );
        videojuego.setId_desarrolladora(rs.getInt("id_desarrolladora"));
        return videojuego;
    }
    private VideojuegoDTO mapearVideojuegoPrestado(ResultSet rs) throws SQLException {
        return new VideojuegoDTO(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getInt("prestamosTotales")
        );
    }

    private void cerrarConexion(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }
}

