package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Cita;

public class CitaDAO {

    private Connection con;

    public CitaDAO() {
        con = ConnBD.conectar();
    }

    public List<Cita> listarProgramadas(int idCliente) {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.id_cita, c.fecha_cita, c.hora_cita, c.estado_cita, "
                + "m.nombre AS mascota, "
                + "s.tipo AS servicio, "
                + "CONCAT(u.nombre, ' ', u.apellido) AS veterinario "
                + "FROM cita c "
                + "LEFT JOIN mascota m ON c.id_mascota = m.id_mascota "
                + "LEFT JOIN tipo_servicio s ON c.id_servicio = s.id_servicio "
                + "LEFT JOIN veterinario v ON c.id_veterinario = v.id_veterinario "
                + "LEFT JOIN usuario u ON v.id_veterinario = u.id_usuario "
                + "WHERE c.id_cliente = ? AND c.estado_cita = 'PROGRAMADA' "
                + "ORDER BY c.fecha_cita ASC, c.hora_cita ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cita c = new Cita();
                    c.setIdCita(rs.getInt("id_cita"));
                    c.setFechaCita(rs.getString("fecha_cita"));
                    c.setHoraCita(rs.getString("hora_cita"));
                    c.setEstadoCita(rs.getString("estado_cita"));
                    c.setNombreMascota(rs.getString("mascota"));
                    c.setNombreServicio(rs.getString("servicio"));
                    c.setNombreVeterinario(rs.getString("veterinario"));
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean veterinarioOcupado(int idVet, String fecha, String hora) {
        String sql = "SELECT COUNT(*) FROM cita "
                + "WHERE id_veterinario=? AND fecha_cita=? AND hora_cita=? "
                + "AND estado_cita='PROGRAMADA'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVet);
            ps.setString(2, fecha);
            ps.setString(3, hora);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true;
    }

    public boolean registrar(Cita c) {
        String sql = "INSERT INTO cita (id_cliente, id_mascota, id_veterinario, "
                + "id_servicio, fecha_cita, hora_cita, motivo, estado_cita) "
                + "VALUES (?,?,?,?,?,?,?,'PROGRAMADA')";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getIdCliente());
            ps.setInt(2, c.getIdMascota());
            ps.setInt(3, c.getIdVeterinario());
            ps.setInt(4, c.getIdServicio());
            ps.setString(5, c.getFechaCita());
            ps.setString(6, c.getHoraCita());
            ps.setString(7, c.getMotivo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean cancelar(int idCita) {
        String sql = "UPDATE cita SET estado_cita='CANCELADA' WHERE id_cita=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Cita> listarAgendaVeterinario(int idVeterinario) {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.*, m.nombre AS mascota, m.raza, m.edad, "
                + "CONCAT(u.nombre, ' ', u.apellido) AS nombre_cliente "
                + "FROM cita c "
                + "JOIN mascota m ON c.id_mascota = m.id_mascota "
                + "JOIN usuario u ON c.id_cliente = u.id_usuario "
                + "WHERE c.id_veterinario = ? AND c.estado_cita = 'PROGRAMADA' "
                + "ORDER BY c.fecha_cita ASC, c.hora_cita ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cita c = new Cita();
                    c.setIdCita(rs.getInt("id_cita"));
                    c.setFechaCita(rs.getString("fecha_cita"));
                    c.setHoraCita(rs.getString("hora_cita"));
                    c.setMotivo(rs.getString("motivo"));
                    c.setNombreMascota(rs.getString("mascota"));
                    c.setRazaMascota(rs.getString("raza"));
                    c.setEdadMascota(rs.getString("edad"));
                    c.setNombreCliente(rs.getString("nombre_cliente"));
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean cambiarEstadoCita(int idCita, String nuevoEstado) {
        String sql = "UPDATE cita SET estado_cita = ? WHERE id_cita = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idCita);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean guardarConsulta(Cita c) {

    String sql = "UPDATE cita SET diagnostico=?, motivo=?, estado_cita='COMPLETADA' WHERE id_cita=?";
    try (PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, c.getDiagnostico());
        ps.setString(2, c.getTratamiento());
        ps.setInt(3, c.getIdCita());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
            e.printStackTrace();
        return false;
        }
    }
    
    public List<Cita> obtenerHistorialMascota(int idMascota) {
    List<Cita> historial = new ArrayList<>();
    String sql = "SELECT fecha_cita, diagnostico, motivo AS tratamiento "
               + "FROM cita WHERE id_mascota = ? AND estado_cita = 'COMPLETADA' "
               + "ORDER BY fecha_cita DESC";
    try (PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idMascota);
        try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cita c = new Cita();
                    c.setFechaCita(rs.getString("fecha_cita"));
                    c.setDiagnostico(rs.getString("diagnostico"));
                    c.setTratamiento(rs.getString("tratamiento"));
                    historial.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    return historial;
    }
}