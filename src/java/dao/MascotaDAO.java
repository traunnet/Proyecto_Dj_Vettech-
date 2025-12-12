package dao;

import modelo.Mascota;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAO {

    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public MascotaDAO() {
        con = ConnBD.conectar();
    }

    // Utility para asegurar conexión
    private boolean ensureConnection() {
        try {
            if (con == null || con.isClosed()) {
                con = ConnBD.conectar();
            }
            return con != null;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // LISTAR POR CLIENTE
    public List<Mascota> listarPorCliente(int idCliente) {
        List<Mascota> lista = new ArrayList<>();
        if (!ensureConnection()) {
            System.out.println("No hay conexión a la BD en listarPorCliente.");
            return lista;
        }

        String sql = "SELECT * FROM mascota WHERE id_cliente=?";
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, idCliente);
            rs = ps.executeQuery();

            while (rs.next()) {
                Mascota m = new Mascota();
                m.setIdMascota(rs.getInt("id_mascota"));
                m.setNombre(rs.getString("nombre"));
                m.setEdad(rs.getInt("edad"));
                m.setEspecie(rs.getString("especie"));
                m.setSexo(rs.getString("sexo"));
                m.setRaza(rs.getString("raza"));
                m.setColor(rs.getString("color"));
                m.setFechaNacimiento(rs.getString("fecha_nacimiento"));
                m.setCantidadVisitas(rs.getInt("cantidad_visitas"));
                m.setEstado(rs.getString("estado"));
                m.setIdCliente(idCliente);
                lista.add(m);
            }

        } catch (Exception e) {
            System.out.println("Error listar mascotas: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }

        return lista;
    }

    // BUSCAR POR ID
    public Mascota buscarPorId(int id) {
        Mascota m = new Mascota();
        if (!ensureConnection()) {
            System.out.println("No hay conexión a la BD en buscarPorId.");
            return m;
        }

        String sql = "SELECT * FROM mascota WHERE id_mascota=?";
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                m.setIdMascota(id);
                m.setNombre(rs.getString("nombre"));
                m.setEdad(rs.getInt("edad"));
                m.setEspecie(rs.getString("especie"));
                m.setSexo(rs.getString("sexo"));
                m.setRaza(rs.getString("raza"));
                m.setColor(rs.getString("color"));
                m.setFechaNacimiento(rs.getString("fecha_nacimiento"));
                m.setCantidadVisitas(rs.getInt("cantidad_visitas"));
                m.setEstado(rs.getString("estado"));
                m.setIdCliente(rs.getInt("id_cliente"));
            }

        } catch (Exception e) {
            System.out.println("Error buscar mascota: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }

        return m;
    }

    // REGISTRAR
    public boolean registrar(Mascota m) {
        if (!ensureConnection()) {
            System.out.println("No hay conexión a la BD en registrar.");
            return false;
        }

        String sql = "INSERT INTO mascota(nombre, edad, especie, sexo, raza, color, fecha_nacimiento, id_cliente) "
                   + "VALUES(?,?,?,?,?,?,?,?)";

        try {
            ps = con.prepareStatement(sql);

            ps.setString(1, m.getNombre());
            ps.setInt(2, m.getEdad());
            ps.setString(3, m.getEspecie());
            ps.setString(4, m.getSexo());
            ps.setString(5, m.getRaza());
            ps.setString(6, m.getColor());

            // Fecha: manejo seguro
            if (m.getFechaNacimiento() == null || m.getFechaNacimiento().trim().isEmpty()) {
                ps.setNull(7, Types.DATE);
            } else {
                try {
                    // intenta parsear a LocalDate y luego convertir a java.sql.Date
                    LocalDate ld = LocalDate.parse(m.getFechaNacimiento().trim());
                    ps.setDate(7, java.sql.Date.valueOf(ld));
                } catch (DateTimeParseException ex) {
                    // formato inválido: registrar NULL y loguear (o puedes lanzar excepción)
                    System.out.println("Formato de fecha inválido en registrar: '" + m.getFechaNacimiento() + "'. Se guardará NULL.");
                    ps.setNull(7, Types.DATE);
                }
            }

            ps.setInt(8, m.getIdCliente());

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (Exception e) {
            System.out.println("Error registrar mascota: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }
    }

    // ACTUALIZAR
    public boolean actualizar(Mascota m) {
        if (!ensureConnection()) {
            System.out.println("No hay conexión a la BD en actualizar.");
            return false;
        }

        // validar id
        if (m.getIdMascota() <= 0) {
            System.out.println("ID de mascota inválido en actualizar: " + m.getIdMascota());
            return false;
        }

        String sql = "UPDATE mascota SET nombre=?, edad=?, especie=?, sexo=?, raza=?, color=?, fecha_nacimiento=? "
                   + "WHERE id_mascota=?";

        try {
            ps = con.prepareStatement(sql);

            ps.setString(1, m.getNombre());
            ps.setInt(2, m.getEdad());
            ps.setString(3, m.getEspecie());
            ps.setString(4, m.getSexo());
            ps.setString(5, m.getRaza());
            ps.setString(6, m.getColor());

            // Fecha: manejo seguro
            if (m.getFechaNacimiento() == null || m.getFechaNacimiento().trim().isEmpty()) {
                ps.setNull(7, Types.DATE);
            } else {
                try {
                    LocalDate ld = LocalDate.parse(m.getFechaNacimiento().trim());
                    ps.setDate(7, java.sql.Date.valueOf(ld));
                } catch (DateTimeParseException ex) {
                    System.out.println("Formato de fecha inválido en actualizar: '" + m.getFechaNacimiento() + "'. Se guardará NULL.");
                    ps.setNull(7, Types.DATE);
                }
            }

            ps.setInt(8, m.getIdMascota());

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (Exception e) {
            System.out.println("Error actualizar mascota: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }
    }

    // CAMBIAR ESTADO
    public boolean cambiarEstado(int id, String nuevoEstado) {
        if (!ensureConnection()) {
            System.out.println("No hay conexión a la BD en cambiarEstado.");
            return false;
        }

        try {
            String sql = "UPDATE mascota SET estado=? WHERE id_mascota=?";
            ps = con.prepareStatement(sql);
            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (Exception e) {
            System.out.println("Error cambiar estado: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }
    }

    // FILTRAR POR NOMBRE
    public List<Mascota> filtrarPorNombre(int idCliente, String nombreFiltro) {
        List<Mascota> lista = new ArrayList<>();
        if (!ensureConnection()) {
            System.out.println("No hay conexión a la BD en filtrarPorNombre.");
            return lista;
        }

        String sql = "SELECT * FROM mascota WHERE id_cliente=? AND nombre LIKE ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, idCliente);
            ps.setString(2, "%" + nombreFiltro + "%");

            rs = ps.executeQuery();

            while (rs.next()) {
                Mascota m = new Mascota();
                m.setIdMascota(rs.getInt("id_mascota"));
                m.setNombre(rs.getString("nombre"));
                m.setEdad(rs.getInt("edad"));
                m.setEspecie(rs.getString("especie"));
                m.setSexo(rs.getString("sexo"));
                m.setRaza(rs.getString("raza"));
                m.setColor(rs.getString("color"));
                m.setFechaNacimiento(rs.getString("fecha_nacimiento"));
                m.setCantidadVisitas(rs.getInt("cantidad_visitas"));
                m.setEstado(rs.getString("estado"));
                m.setIdCliente(idCliente);

                lista.add(m);
            }
        } catch (Exception e) {
            System.out.println("Error filtrar mascotas: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
        }

        return lista;
    }
}
