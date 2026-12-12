package cl.duoc.lspd.dao;

import cl.duoc.lspd.conexion.ConexionBD;
import cl.duoc.lspd.model.CasoPolicial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class CasoPolicialDAOImpl implements CasoPolicialDAO {


    @Override
    public List<CasoPolicial> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT codigo_caso, nombre_operativo, zona
                FROM caso_policial
                ORDER BY codigo_caso
                """;

        List<CasoPolicial> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigoCaso = rs.getString("codigo_caso");
                String nombreOperativo = rs.getString("nombre_operativo");
                String zona = rs.getString("zona");

                CasoPolicial caso = new CasoPolicial(codigoCaso, nombreOperativo, zona);
                lista.add(caso);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de casos policiales.", e);
        }
    }


    @Override
    public void insertar(CasoPolicial caso) throws PersistenciaException {
        String sql = """
                INSERT INTO caso_policial (codigo_caso, nombre_operativo, zona)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            if (existeCodigoCaso(conn, caso.getCodigoCaso())) {
                throw new PersistenciaException
                        ("Ya existe un caso policial con el código " + caso.getCodigoCaso() + ".");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, caso.getCodigoCaso());
                ps.setString(2, caso.getNombreOperativo());
                ps.setString(3, caso.getZona());
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el caso policial.", e);
        }
    }

    private boolean existeCodigoCaso(Connection conn, String codigoCaso) throws SQLException {
        String sql = "SELECT COUNT(*) FROM caso_policial WHERE codigo_caso = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoCaso);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}