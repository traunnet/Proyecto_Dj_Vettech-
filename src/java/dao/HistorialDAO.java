package dao;

import modelo.HistorialClinico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HistorialDAO {
    
    public List<HistorialClinico> obtenerPorMascota(int idMascota) {
        List<HistorialClinico> lista = new ArrayList<>();
        
        // Consulta SQL con JOINs para traer nombres de veterinario y servicio
        String sql = "SELECT h.*, u.nombre as nom_vet, s.tipo as nom_serv " +
                     "FROM historial_clinico h " +
                     "LEFT JOIN usuario u ON h.id_veterinario = u.id_usuario " +
                     "LEFT JOIN tipo_servicio s ON h.id_servicio = s.id_servicio " +
                     "WHERE h.id_mascota = ? ORDER BY h.fecha DESC";
        
        // CAMBIO AQUÍ: Se usa ConnBD.conectar() en lugar de Conexion.conectar()
        try (Connection con = ConnBD.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idMascota);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HistorialClinico h = new HistorialClinico();
                    h.setIdHistorial(rs.getInt("id_historial"));
                    h.setFecha(rs.getDate("fecha"));
                    h.setMotivoConsulta(rs.getString("motivo_consulta"));
                    h.setDiagnostico(rs.getString("diagnostico"));
                    h.setTratamiento(rs.getString("tratamiento"));
                    h.setMedicacion(rs.getString("medicacion"));
                    h.setFrecuencia(rs.getString("frecuencia"));
                    
                    // Asegúrate de que estos campos existan en tu clase modelo.HistorialClinico
                    h.setNombreVeterinario(rs.getString("nom_vet"));
                    h.setNombreServicio(rs.getString("nom_serv"));
                    
                    lista.add(h);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener historial: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }
}