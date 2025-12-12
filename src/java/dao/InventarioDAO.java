package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.ProductoInventario;

public class InventarioDAO {
    private Connection con;

    public InventarioDAO() { con = ConnBD.conectar(); }

    public List<ProductoInventario> listarTodo() {
        List<ProductoInventario> lista = new ArrayList<>();
        String sql = "SELECT i.id_inventario, tp.nombre_producto, tp.categoria, tp.precio_unitario, i.cantidad " +
                     "FROM inventario i JOIN tipo_producto tp ON i.id_tipo_producto = tp.id_tipo_producto";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProductoInventario p = new ProductoInventario();
                p.setIdInventario(rs.getInt("id_inventario"));
                p.setNombre(rs.getString("nombre_producto"));
                p.setCategoria(rs.getString("categoria"));
                p.setPrecio(rs.getDouble("precio_unitario"));
                p.setStock(rs.getInt("cantidad"));
                lista.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean actualizarStock(int idInv, int cantidad, boolean esResta) {
        String sql = esResta ? "UPDATE inventario SET cantidad = cantidad - ? WHERE id_inventario = ?" 
                             : "UPDATE inventario SET cantidad = cantidad + ? WHERE id_inventario = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idInv);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean editarProducto(ProductoInventario p) {
        String sql = "UPDATE tipo_producto tp JOIN inventario i ON tp.id_tipo_producto = i.id_tipo_producto " +
                     "SET tp.nombre_producto = ?, tp.precio_unitario = ? WHERE i.id_inventario = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getIdInventario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}