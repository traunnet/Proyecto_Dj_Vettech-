package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import modelo.Veterinario;

public class VeterinarioDAO {

    private Connection con;

    public VeterinarioDAO() {
        con = ConnBD.conectar();
    }

    // ===========================================================
    // LISTAR
    // ===========================================================
    public List<Veterinario> listarV() {
        List<Veterinario> lista = new ArrayList<>();

        String sql = "SELECT v.id_veterinario, v.numero_licencia, v.especialidad, " +
                     "v.anios_experiencia, " +
                     "u.nombre AS usuario_nombre, u.apellido AS usuario_apellido " +
                     "FROM veterinario v " +
                     "INNER JOIN usuario u ON v.id_veterinario = u.id_usuario " +
                     "ORDER BY v.id_veterinario DESC";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Veterinario v = new Veterinario();
                v.setId_veterinario(rs.getInt("id_veterinario"));
                v.setNumero_licencia(rs.getString("numero_licencia"));
                v.setEspecialidad(rs.getString("especialidad"));
                v.setAnios_experiencia(rs.getInt("anios_experiencia"));

                v.setNombreUsuario(rs.getString("usuario_nombre"));
                v.setApellidoUsuario(rs.getString("usuario_apellido"));

                lista.add(v);
            }

        } catch (SQLException e) {
            System.err.println("ERROR listarV(): " + e.getMessage());
        }

        return lista;
    }

    // ===========================================================
    // INSERTAR (IMPORTANTE)
    // ===========================================================
    // En tu BD v.id_veterinario = usuario.id_usuario
    public void guardar(Veterinario v) {

        String sql = "INSERT INTO veterinario " +
                     "(id_veterinario, numero_licencia, especialidad, anios_experiencia) " +
                     "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, v.getId_veterinario()); // mismo id del usuario
            ps.setString(2, v.getNumero_licencia());
            ps.setString(3, v.getEspecialidad());
            ps.setInt(4, v.getAnios_experiencia());

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("ERROR guardando veterinario: " + e.getMessage());
        }
    }

    // ===========================================================
    // BUSCAR
    // ===========================================================
    public Veterinario buscar(int id) {

        String sql = "SELECT v.id_veterinario, v.numero_licencia, v.especialidad, " +
                     "v.anios_experiencia, " +
                     "u.nombre AS usuario_nombre, u.apellido AS usuario_apellido " +
                     "FROM veterinario v " +
                     "INNER JOIN usuario u ON v.id_veterinario = u.id_usuario " +
                     "WHERE v.id_veterinario = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Veterinario v = new Veterinario();

                v.setId_veterinario(rs.getInt("id_veterinario"));
                v.setNumero_licencia(rs.getString("numero_licencia"));
                v.setEspecialidad(rs.getString("especialidad"));
                v.setAnios_experiencia(rs.getInt("anios_experiencia"));
                v.setNombreUsuario(rs.getString("usuario_nombre"));
                v.setApellidoUsuario(rs.getString("usuario_apellido"));

                return v;
            }

        } catch (SQLException e) {
            System.err.println("ERROR buscar(): " + e.getMessage());
        }

        return null;
    }

    // ===========================================================
    // EXISTE (VERIFICA POR ID VETERINARIO)
    // ===========================================================
    public boolean existePorUsuario(int id_usuario) {

        String sql = "SELECT COUNT(*) FROM veterinario WHERE id_veterinario = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id_usuario);

            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.err.println("ERROR existePorUsuario: " + e.getMessage());
        }

        return false;
    }

    // ===========================================================
    // ACTUALIZAR
    // ===========================================================
    public void actualizar(Veterinario v) {

        String sql = "UPDATE veterinario SET " +
                     "numero_licencia=?, especialidad=?, anios_experiencia=? " +
                     "WHERE id_veterinario=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, v.getNumero_licencia());
            ps.setString(2, v.getEspecialidad());
            ps.setInt(3, v.getAnios_experiencia());
            ps.setInt(4, v.getId_veterinario());

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("ERROR actualizar(): " + e.getMessage());
        }
    }

    // ===========================================================
    // ELIMINAR
    // ===========================================================
    public void eliminar(int id) {

        String sql = "DELETE FROM veterinario WHERE id_veterinario = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("ERROR eliminar(): " + e.getMessage());
        }
    }
}
