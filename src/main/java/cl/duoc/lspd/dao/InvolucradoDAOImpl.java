package cl.duoc.lspd.dao;

import cl.duoc.lspd.conexion.ConexionBD;
import cl.duoc.lspd.model.Delincuente;
import cl.duoc.lspd.model.Involucrado;
import cl.duoc.lspd.model.Oficial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


public class InvolucradoDAOImpl implements InvolucradoDAO {


    private static final int TIPO_DELINCUENTE = 1;
    private static final int TIPO_OFICIAL = 2;

    private static final int MAX_INVOLUCRADOS_POR_CASO = 6;
    private static final int MAX_DELINCUENTES_ACTIVOS = 10;
    private static final int MAX_OFICIALES_ACTIVOS = 8;


    @Override
    public List<Involucrado> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, id_tipo, codigo_ficha, nombre, edad, porta_arma, estado, codigo_caso,
                       nivel_busqueda, nivel_peligro, rango, nivel_respeto
                FROM involucrado
                ORDER BY id
                """;

        List<Involucrado> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String codigoFicha = rs.getString("codigo_ficha");
                String nombre = rs.getString("nombre");
                int edad = rs.getInt("edad");
                boolean portaArma = rs.getBoolean("porta_arma");
                String estado = rs.getString("estado");
                String codigoCaso = rs.getString("codigo_caso");

                Involucrado involucrado;

                if (idTipo == TIPO_DELINCUENTE) {
                    involucrado = new Delincuente(
                            codigoFicha,
                            nombre,
                            edad,
                            portaArma,
                            estado,
                            codigoCaso,
                            rs.getInt("nivel_busqueda"),
                            rs.getString("nivel_peligro")
                    );
                } else {
                    involucrado = new Oficial(
                            codigoFicha,
                            nombre,
                            edad,
                            portaArma,
                            estado,
                            codigoCaso,
                            rs.getString("rango"),
                            rs.getInt("nivel_respeto")
                    );
                }

                involucrado.setId(id);
                lista.add(involucrado);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de involucrados.", e);
        }
    }


    @Override
    public void insertar(Involucrado involucrado) throws PersistenciaException {
        String sql = """
                INSERT INTO involucrado (id_tipo, codigo_ficha, nombre, edad, porta_arma, estado, codigo_caso,
                                         nivel_busqueda, nivel_peligro, rango, nivel_respeto)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            validarReglasNegocio(conn, involucrado, 0);

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                cargarParametros(ps, involucrado);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        involucrado.setId(keys.getInt(1));
                    } else {
                        throw new SQLException("No se obtuvo el ID generado del involucrado.");
                    }
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el involucrado.", e);
        }
    }


    @Override
    public void actualizar(Involucrado involucrado) throws PersistenciaException {
        String sql = """
                UPDATE involucrado
                SET id_tipo = ?, codigo_ficha = ?, nombre = ?, edad = ?, porta_arma = ?, estado = ?, codigo_caso = ?,
                    nivel_busqueda = ?, nivel_peligro = ?, rango = ?, nivel_respeto = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            validarReglasNegocio(conn, involucrado, involucrado.getId());

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                cargarParametros(ps, involucrado);
                ps.setInt(12, involucrado.getId());
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del involucrado.", e);
        }
    }


    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM involucrado WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el involucrado.", e);
        }
    }


    private void cargarParametros(PreparedStatement ps, Involucrado involucrado) throws SQLException {
        if (involucrado instanceof Delincuente delincuente) {
            ps.setInt(1, TIPO_DELINCUENTE);
            ps.setString(2, delincuente.getCodigoFicha());
            ps.setString(3, delincuente.getNombre());
            ps.setInt(4, delincuente.getEdad());
            ps.setBoolean(5, delincuente.isPortaArma());
            ps.setString(6, delincuente.getEstado());
            ps.setString(7, delincuente.getCodigoCaso());
            ps.setInt(8, delincuente.getNivelBusqueda());
            ps.setString(9, delincuente.getNivelPeligro());
            ps.setNull(10, Types.VARCHAR); // rango queda NULL
            ps.setNull(11, Types.INTEGER); // nivel_respeto queda NULL

        } else if (involucrado instanceof Oficial oficial) {
            ps.setInt(1, TIPO_OFICIAL);
            ps.setString(2, oficial.getCodigoFicha());
            ps.setString(3, oficial.getNombre());
            ps.setInt(4, oficial.getEdad());
            ps.setBoolean(5, oficial.isPortaArma());
            ps.setString(6, oficial.getEstado());
            ps.setString(7, oficial.getCodigoCaso());
            ps.setNull(8, Types.INTEGER);  // nivel_busqueda queda NULL
            ps.setNull(9, Types.VARCHAR);  // nivel_peligro queda NULL
            ps.setString(10, oficial.getRango());
            ps.setInt(11, oficial.getNivelRespeto());
        }
    }

    private void validarReglasNegocio(Connection conn, Involucrado involucrado, int idExcluir)
            throws SQLException, PersistenciaException {

        if (existeCodigoFicha(conn, involucrado.getCodigoFicha(), idExcluir)) {
            throw new PersistenciaException(
                    "Ya existe un involucrado con el código de ficha " + involucrado.getCodigoFicha() + ".");
        }

        if (contarPorCaso(conn, involucrado.getCodigoCaso(), idExcluir) >= MAX_INVOLUCRADOS_POR_CASO) {
            throw new PersistenciaException(
                    "El caso " + involucrado.getCodigoCaso()
                            + " ya alcanzó el máximo de " + MAX_INVOLUCRADOS_POR_CASO + " involucrados.");
        }


        if (!Involucrado.ESTADO_ARCHIVADO.equals(involucrado.getEstado())) {
            int idTipo = (involucrado instanceof Delincuente) ? TIPO_DELINCUENTE : TIPO_OFICIAL;
            int limite = (idTipo == TIPO_DELINCUENTE) ? MAX_DELINCUENTES_ACTIVOS : MAX_OFICIALES_ACTIVOS;

            if (contarActivosPorTipo(conn, idTipo, idExcluir) >= limite) {
                throw new PersistenciaException(
                        "Se alcanzó la capacidad máxima de " + limite + " registros no archivados para tipo "
                                + involucrado.getTipo() + ".");
            }
        }
    }

    private boolean existeCodigoFicha(Connection conn, String codigoFicha, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM involucrado WHERE codigo_ficha = ? AND id <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoFicha);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private int contarPorCaso(Connection conn, String codigoCaso, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM involucrado WHERE codigo_caso = ? AND id <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoCaso);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int contarActivosPorTipo(Connection conn, int idTipo, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM involucrado WHERE id_tipo = ? AND estado <> ? AND id <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTipo);
            ps.setString(2, Involucrado.ESTADO_ARCHIVADO);
            ps.setInt(3, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}