package beans;

import dao.HistorialDAO;
import modelo.HistorialClinico;
import javax.faces.bean.ManagedBean; 
import javax.faces.bean.ViewScoped;    
import java.io.Serializable;
import java.util.List;

@ManagedBean(name = "historialBean") 
@ViewScoped 
public class HistorialBean implements Serializable {

    private List<HistorialClinico> listaHistorial;
    private String nombreMascotaSeleccionada;
    // Instanciamos el DAO
    private final HistorialDAO hDao = new HistorialDAO();

    public HistorialBean() {
    }

    public void cargarHistorialMascota(int idMascota, String nombre) {
        this.nombreMascotaSeleccionada = nombre;
        this.listaHistorial = hDao.obtenerPorMascota(idMascota);
    }

    // Getters y Setters necesarios para JSF
    public List<HistorialClinico> getListaHistorial() { return listaHistorial; }
    public void setListaHistorial(List<HistorialClinico> listaHistorial) { this.listaHistorial = listaHistorial; }
    public String getNombreMascotaSeleccionada() { return nombreMascotaSeleccionada; }
    public void setNombreMascotaSeleccionada(String nombreMascotaSeleccionada) { this.nombreMascotaSeleccionada = nombreMascotaSeleccionada; }
}