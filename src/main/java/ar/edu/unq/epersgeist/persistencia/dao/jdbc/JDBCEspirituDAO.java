package ar.edu.unq.epersgeist.persistencia.dao.jdbc;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.persistencia.dao.EspirituDAO;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituYaExisteEnBDException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public record JDBCEspirituDAO() implements EspirituDAO {

    public Espiritu crear(Espiritu espiritu) {
        return JDBCConnector.getInstance().execute( conn -> {
            if (espiritu.getId() != null) {
                throw new EspirituYaExisteEnBDException();
            }
            try{
                var ps = prepareInsertQueryStatement(espiritu, conn);
                var rs = ps.executeQuery();
                rs.next(); //Para mover a la primer columna, la del id
                espiritu.setId(rs.getLong(1));
                return espiritu;
            }catch (SQLException e){
                throw new RuntimeException(e);
            }
        });
    }

    //prepareInsertQueryStatement para usarlo en crear
    private static PreparedStatement prepareInsertQueryStatement(Espiritu espiritu, Connection conn) throws SQLException {
        var ps = conn.prepareStatement("INSERT INTO espiritu (tipo, nombre, nivelDeConexion) VALUES (?,?,?) RETURNING id");
        ps.setString(1, espiritu.getTipo());
        ps.setString(2, espiritu.getNombre());
        ps.setInt(3, espiritu.getNivelDeConexion());
        return ps;
    }

    public Espiritu recuperar(Long idDelEspiritu) {
        return JDBCConnector.getInstance().execute(conn -> {
            try {
                var ps = prepareSelectQueryStatement(idDelEspiritu, conn);
                var resultSet = ps.executeQuery();

                if (resultSet.next()) {
                    return buildEspirituFromCurrentRow(resultSet);
                } else {
                    throw new EspirituInexistenteEnBDException();
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static Espiritu buildEspirituFromCurrentRow(ResultSet rs) throws SQLException {
        return new Espiritu(
                rs.getLong("id"),
                rs.getString("tipo"),
                rs.getInt("nivelDeConexion"),
                rs.getString("nombre")
        );
    }

    //prepareSelectQueryStatement para usarlo en recuperar
    private static PreparedStatement prepareSelectQueryStatement(Long idDelEspiritu, Connection conn) throws SQLException {
        var ps = conn.prepareStatement("SELECT * FROM espiritu WHERE id = ?");
        ps.setLong(1, idDelEspiritu);
        return ps;
    }

    public List<Espiritu> recuperarTodos() {
        return JDBCConnector.getInstance().execute(conn -> {
            try {
                List<Espiritu> espiritus = new ArrayList<>();
                var ps = conn.prepareStatement("SELECT * FROM espiritu ORDER BY nombre ASC");
                var resultSet = ps.executeQuery();

                while (resultSet.next()) {
                    espiritus.add(buildEspirituFromCurrentRow(resultSet));
                }

                return espiritus;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    //Actualiza el espíritu recibido por parámetro.
    public void actualizar(Espiritu espiritu) {
          JDBCConnector.getInstance().execute(conn ->{
            if (espiritu.getId() == null) {
                throw new EspirituInexistenteEnBDException();
            }
            try{
                var ps = prepareUpdateQueryStatement(espiritu, conn);
                int filasAfectadas = ps.executeUpdate();

                if (filasAfectadas == 0) {
                    throw new EspirituInexistenteEnBDException();
                }

                return null;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
         });
    }

    private static PreparedStatement prepareUpdateQueryStatement(Espiritu espiritu, Connection conn) throws SQLException {
        var ps = conn.prepareStatement("UPDATE espiritu SET tipo = ?, nombre = ?, nivelDeConexion = ? WHERE id = ?");
        ps.setString(1, espiritu.getTipo());
        ps.setString(2, espiritu.getNombre());
        ps.setInt(3,espiritu.getNivelDeConexion());
        ps.setLong(4,espiritu.getId());
        return ps;
    }


    public void eliminar(Long idDelEspiritu) {
        JDBCConnector.getInstance().execute (conn -> {
            try {
                var ps = prepareDeleteQueryStatement(idDelEspiritu, conn);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new EspirituInexistenteEnBDException();
                }
                return null;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    //prepareDeleteQueryStatement para usarlo en eliminar
    private static PreparedStatement prepareDeleteQueryStatement(Long id, Connection conn) throws SQLException {
        var ps = conn.prepareStatement("DELETE FROM espiritu WHERE id =  ? ");
        ps.setLong(1, id);
        return ps;
    }


    //En el ejemplo se usa para correr los test, ejecuta el createAll.sql que crea la tabla personaje
    //en nuestro caso lo adaptamos el createAll.sql para que cree la tabla espiritu con sus atributos
    public JDBCEspirituDAO() {
        try {
            var uri = getClass().getClassLoader().getResource("createAll.sql").toURI();
            var initializeScript = Files.readString(Paths.get(uri));
            JDBCConnector.getInstance().execute(conn -> {
                try {
                    var ps = conn.prepareStatement(initializeScript);
                    return ps.execute();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}