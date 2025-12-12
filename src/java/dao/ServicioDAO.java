package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Servicio;

public class ServicioDAO {

    private Connection con;

    public ServicioDAO() {
        con = ConnBD.conectar();
    }

    public List<Servicio> listar() {
        List<Servicio> lista = new ArrayList<>();

        String sql = "SELECT id_servicio, tipo, descripcion, precio, duracion "
                   + "FROM tipo_servicio ORDER BY tipo ASC";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Servicio s = new Servicio();
                s.setIdServicio(rs.getInt("id_servicio"));
                s.setTipo(rs.getString("tipo"));
                s.setDescripcion(rs.getString("descripcion"));
                s.setPrecio(rs.getDouble("precio"));
                s.setDuracion(rs.getString("duracion"));
                lista.add(s);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public Servicio buscar(int id) {
        Servicio s = null;
        String sql = "SELECT id_servicio, tipo, descripcion, precio, duracion "
                   + "FROM tipo_servicio WHERE id_servicio = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s = new Servicio();
                    s.setIdServicio(rs.getInt("id_servicio"));
                    s.setTipo(rs.getString("tipo"));
                    s.setDescripcion(rs.getString("descripcion"));
                    s.setPrecio(rs.getDouble("precio"));
                    s.setDuracion(rs.getString("duracion"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return s;
    }

    public boolean insertar(Servicio s) {
        String sql = "INSERT INTO tipo_servicio (tipo, descripcion, precio, duracion) "
                   + "VALUES (?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getTipo());
            ps.setString(2, s.getDescripcion());
            ps.setDouble(3, s.getPrecio());
            ps.setString(4, s.getDuracion());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean actualizar(Servicio s) {
        String sql = "UPDATE tipo_servicio "
                   + "SET tipo = ?, descripcion = ?, precio = ?, duracion = ? "
                   + "WHERE id_servicio = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getTipo());
            ps.setString(2, s.getDescripcion());
            ps.setDouble(3, s.getPrecio());
            ps.setString(4, s.getDuracion());
            ps.setInt(5, s.getIdServicio());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM tipo_servicio WHERE id_servicio = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
