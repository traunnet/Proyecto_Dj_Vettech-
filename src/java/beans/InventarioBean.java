package beans;

import dao.InventarioDAO;
import modelo.ProductoInventario;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.application.FacesMessage;
import java.io.Serializable;
import java.util.List;

@ManagedBean
@ViewScoped
public class InventarioBean implements Serializable {
    private List<ProductoInventario> productos;
    private InventarioDAO invDao = new InventarioDAO();
    private ProductoInventario productoSeleccionado = new ProductoInventario();
    private int cantidadOperacion = 1;

    public void cargarProductos() { productos = invDao.listarTodo(); }

    public void registrarVenta(ProductoInventario p) {
        if (p.getStock() >= cantidadOperacion) {
            if (invDao.actualizarStock(p.getIdInventario(), cantidadOperacion, true)) {
                mensaje("Venta Exitosa", "Stock disminuido.");
                cargarProductos();
            }
        } else {
            mensajeError("Error", "No hay suficiente stock.");
        }
    }

    public void registrarEntrada() {
        if (invDao.actualizarStock(productoSeleccionado.getIdInventario(), cantidadOperacion, false)) {
            mensaje("Entrada Registrada", "Stock aumentado.");
            cargarProductos();
        }
    }

    public void guardarEdicion() {
        if (invDao.editarProducto(productoSeleccionado)) {
            mensaje("Actualizado", "Datos del producto modificados.");
            cargarProductos();
        }
    }

    private void mensaje(String resumen, String detalle) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, resumen, detalle));
    }
    
    private void mensajeError(String resumen, String detalle) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, resumen, detalle));
    }

    // Getters y Setters
    public List<ProductoInventario> getProductos() { if(productos == null) cargarProductos(); return productos; }
    public ProductoInventario getProductoSeleccionado() { return productoSeleccionado; }
    public void setProductoSeleccionado(ProductoInventario p) { this.productoSeleccionado = p; }
    public int getCantidadOperacion() { return cantidadOperacion; }
    public void setCantidadOperacion(int c) { this.cantidadOperacion = c; }
}