package beans;

import dao.MascotaDAO;
import modelo.Mascota;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;

@ManagedBean(name = "mascotaBean")
@ViewScoped
public class MascotaBean implements Serializable {

    private Mascota mascota = new Mascota();
    private MascotaDAO mascotaDAO = new MascotaDAO();

    private int idCliente;
    private int idMascotaTemp;
    private String filtroNombre = "";

    public Mascota getMascota() { return mascota; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public int getIdMascotaTemp() { return idMascotaTemp; }
    public void setIdMascotaTemp(int idMascotaTemp) { this.idMascotaTemp = idMascotaTemp; }

    public String getFiltroNombre() { return filtroNombre; }
    public void setFiltroNombre(String filtroNombre) { this.filtroNombre = filtroNombre; }

    public void cargarClienteDesdeSesion() {
        Object obj = FacesContext.getCurrentInstance()
                .getExternalContext().getSessionMap().get("id_usuario");

        try {
            if (obj instanceof Integer) {
                idCliente = (Integer) obj;
            } else if (obj != null) {
                idCliente = Integer.parseInt(obj.toString());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void nuevaMascota() {
        mascota = new Mascota();
        mascota.setIdCliente(idCliente);
    }

    public void cargarPorTemp() {
        if (idMascotaTemp > 0) {
            mascota = mascotaDAO.buscarPorId(idMascotaTemp);
        }
    }

    public String registrar() {
        try {
            mascota.setIdCliente(idCliente);

            // Trim fecha para evitar espacios que rompan la conversión
            if (mascota.getFechaNacimiento() != null) {
                mascota.setFechaNacimiento(mascota.getFechaNacimiento().trim());
            }

            calcularEdad();

            if (!mascotaDAO.registrar(mascota)) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al guardar", null));
                return null;
            }

            return "index?faces-redirect=true";

        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error inesperado: " + e.getMessage(), null));
            return null;
        }
    }

    public String actualizar() {
        try {
            if (mascota.getFechaNacimiento() != null) {
                mascota.setFechaNacimiento(mascota.getFechaNacimiento().trim());
            }

            calcularEdad();

            if (!mascotaDAO.actualizar(mascota)) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al actualizar", null));
                return null;
            }

            return "index?faces-redirect=true";

        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error inesperado: " + e.getMessage(), null));
            return null;
        }
    }

    public void calcularEdad() {
        try {
            if (mascota.getFechaNacimiento() == null || mascota.getFechaNacimiento().trim().isEmpty()) {
                mascota.setEdad(0);
                return;
            }

            LocalDate nac = LocalDate.parse(mascota.getFechaNacimiento().trim());
            int años = Period.between(nac, LocalDate.now()).getYears();
            mascota.setEdad(años);

        } catch (Exception e) {
            mascota.setEdad(0);
        }
    }

    public java.util.List<Mascota> getListaMascotasFiltradas() {
        try {
            if (filtroNombre == null || filtroNombre.trim().isEmpty()) {
                return mascotaDAO.listarPorCliente(idCliente);
            }
            return mascotaDAO.filtrarPorNombre(idCliente, filtroNombre.trim());
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }
}
