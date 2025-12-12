package beans;

import dao.CitaDAO;
import modelo.Cita;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.application.FacesMessage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@ManagedBean
@ViewScoped
public class AgendaVetBean implements Serializable {

    private List<Cita> citasHoy = new ArrayList<>();
    private Cita citaSeleccionada;
    private CitaDAO citaDAO = new CitaDAO();
    private int idVet;

    @PostConstruct
    public void init() {
        Object id = FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("id_usuario");
        
        if (id != null) {
            idVet = Integer.parseInt(id.toString());
            cargarAgenda();
        }
    }

    public void cargarAgenda() {
        citasHoy = citaDAO.listarAgendaVeterinario(idVet);
        if (citasHoy == null) {
            citasHoy = new ArrayList<>();
        }
    }

    public void seleccionarCita(Cita c) {
        this.citaSeleccionada = c;
    }

    public void marcarCompletada(int idCita) {
        boolean ok = citaDAO.cambiarEstadoCita(idCita, "COMPLETADA");
        if (ok) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Cita marcada como completada."));
            cargarAgenda();
        } else {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar la cita."));
        }
    }
    
    public void registrarHistorial() {
    if (citaSeleccionada != null) {
        boolean ok = citaDAO.guardarConsulta(citaSeleccionada);
        if (ok) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Historial clínico guardado correctamente."));
                citaSeleccionada = null; // Cerramos el formulario
                cargarAgenda();
            }
        }
    }

    public List<Cita> getCitasHoy() { return citasHoy; }
    public void setCitasHoy(List<Cita> citasHoy) { this.citasHoy = citasHoy; }
    
    public Cita getCitaSeleccionada() { return citaSeleccionada; }
    public void setCitaSeleccionada(Cita citaSeleccionada) { this.citaSeleccionada = citaSeleccionada; }
}