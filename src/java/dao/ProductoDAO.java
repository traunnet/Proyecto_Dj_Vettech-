package dao;

import modelo.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public List<Producto> listarParaTienda() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.*, i.id_inventario, i.cantidad " +
                     "FROM tipo_producto p " +
                     "JOIN inventario i ON p.id_tipo_producto = i.id_tipo_producto " +
                     "WHERE i.cantidad > 0";

        try (Connection con = ConnBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto();
                p.setIdTipoProducto(rs.getInt("id_tipo_producto"));
                p.setIdInventario(rs.getInt("id_inventario"));
                p.setNombre(rs.getString("nombre_producto"));
                p.setCategoria(rs.getString("categoria"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecio(rs.getDouble("precio_unitario"));
                p.setStock(rs.getInt("cantidad"));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}