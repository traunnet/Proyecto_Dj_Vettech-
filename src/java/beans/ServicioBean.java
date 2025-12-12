package beans;

import dao.ServicioDAO;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import modelo.Servicio;

@ManagedBean
@ViewScoped
public class ServicioBean implements Serializable {

    private Servicio servicio = new Servicio();
    private List<Servicio> listaServicios;

    private ServicioDAO dao = new ServicioDAO();

    public ServicioBean() {
    }

    public List<Servicio> getListaServicios() {
        if (listaServicios == null) {
            listaServicios = dao.listar();
        }
        return listaServicios;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public void guardar() {
        boolean ok;

        if (servicio.getIdServicio() == 0) {
            ok = dao.insertar(servicio);
        } else {
            ok = dao.actualizar(servicio);
        }

        if (ok) {
            try {
                FacesContext.getCurrentInstance().getExternalContext()
                        .redirect("servicios.xhtml");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void editar(int id) {
        Servicio s = dao.buscar(id);
        if (s != null) {
            servicio = s;
        }
    }

    public void eliminar(int id) {
        dao.eliminar(id);
        listaServicios = dao.listar();
    }

    public void limpiar() {
        servicio = new Servicio();
    }
}
