package beans;

import dao.ProductoDAO;
import modelo.Producto;
import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;
import java.sql.*;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import dao.ConnBD;

@ManagedBean
@SessionScoped
public class TiendaBean implements Serializable {

    private List<Producto> productos;
    private List<ItemCarrito> carrito = new ArrayList<>();
    private double totalCarrito = 0;
    private final ProductoDAO pDao = new ProductoDAO();
    private int idUltimaVenta = 0;

    public static class ItemCarrito {
        private Producto producto;
        private int cantidad;

        public ItemCarrito(Producto producto, int cantidad) {
            this.producto = producto;
            this.cantidad = cantidad;
        }

        public Producto getProducto() { return producto; }
        public void setProducto(Producto producto) { this.producto = producto; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
        public double getSubtotal() { return producto.getPrecio() * cantidad; }
    }

    @PostConstruct
    public void init() {
        cargarProductos();
    }

    public void cargarProductos() {
        productos = pDao.listarParaTienda();
    }

    public void agregarAlCarrito(Producto p) {
        for (ItemCarrito item : carrito) {
            if (item.getProducto().getIdInventario() == p.getIdInventario()) {
                if (item.getCantidad() < p.getStock()) {
                    item.setCantidad(item.getCantidad() + 1);
                }
                calcularTotal();
                return;
            }
        }
        if (p.getStock() > 0) {
            carrito.add(new ItemCarrito(p, 1));
            calcularTotal();
        }
    }

    public void eliminarDelCarrito(ItemCarrito item) {
        carrito.remove(item);
        calcularTotal();
    }

    public void calcularTotal() {
        totalCarrito = carrito.stream().mapToDouble(ItemCarrito::getSubtotal).sum();
    }

    public void limpiarVentaActual() {
        this.idUltimaVenta = 0;
        this.carrito.clear();
        this.totalCarrito = 0;
        cargarProductos();
    }

    public String finalizarCompra(int idCliente) {
        if (carrito.isEmpty()) return null;

        Connection con = null;
        try {
            con = ConnBD.conectar();
            con.setAutoCommit(false);

            String sqlVenta = "INSERT INTO ventas (id_cliente, fecha_venta, total) VALUES (?, NOW(), ?)";
            PreparedStatement psVenta = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setInt(1, idCliente);
            psVenta.setDouble(2, totalCarrito);
            psVenta.executeUpdate();

            ResultSet rs = psVenta.getGeneratedKeys();
            if (rs.next()) {
                idUltimaVenta = rs.getInt(1);
            }

            String sqlDetalle = "INSERT INTO detalle_venta (id_venta, id_inventario, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
            String sqlStock = "UPDATE inventario SET cantidad = cantidad - ? WHERE id_inventario = ?";
            
            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            PreparedStatement psStock = con.prepareStatement(sqlStock);

            for (ItemCarrito item : carrito) {
                psDetalle.setInt(1, idUltimaVenta);
                psDetalle.setInt(2, item.getProducto().getIdInventario());
                psDetalle.setInt(3, item.getCantidad());
                psDetalle.setDouble(4, item.getProducto().getPrecio());
                psDetalle.addBatch();

                psStock.setInt(1, item.getCantidad());
                psStock.setInt(2, item.getProducto().getIdInventario());
                psStock.addBatch();
            }

            psDetalle.executeBatch();
            psStock.executeBatch();
            con.commit();
            
            return "SUCCESS";

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            idUltimaVenta = 0;
            return "ERROR";
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public List<Producto> getProductos() { return productos; }
    public List<ItemCarrito> getCarrito() { return carrito; }
    public double getTotalCarrito() { return totalCarrito; }
    public int getIdUltimaVenta() { return idUltimaVenta; }
    public void setIdUltimaVenta(int idUltimaVenta) { this.idUltimaVenta = idUltimaVenta; }
}