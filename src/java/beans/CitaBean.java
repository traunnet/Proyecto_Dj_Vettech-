package beans;

import dao.CitaDAO;
import dao.MascotaDAO;
import dao.ServicioDAO;
import dao.VeterinarioDAO;
import modelo.Cita;
import modelo.Mascota;
import modelo.Servicio;
import modelo.Veterinario;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.application.FacesMessage;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ManagedBean
@ViewScoped
public class CitaBean implements Serializable {

    private int idCliente;
    private Cita cita = new Cita();

    private List<Cita> todasLasCitas = new ArrayList<>();
    private List<Cita> citasFiltradas = new ArrayList<>();
    private List<Mascota> mascotas = new ArrayList<>();
    private List<Servicio> servicios = new ArrayList<>();
    private List<Veterinario> veterinarios = new ArrayList<>();

    private String filtroMascota;
    private String filtroVeterinario;

    private CitaDAO citaDAO = new CitaDAO();
    private MascotaDAO mascotaDAO = new MascotaDAO();
    private ServicioDAO servicioDAO = new ServicioDAO();
    private VeterinarioDAO veterinarioDAO = new VeterinarioDAO();

    @PostConstruct
    public void init() {
        cargarClienteDesdeSesion();
    }

    public void cargarClienteDesdeSesion() {
        Object id = FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("id_cliente");

        if (id == null) {
            redirigirLogin();
            return;
        }

        try {
            idCliente = Integer.parseInt(id.toString());
        } catch (NumberFormatException e) {
            idCliente = 0;
        }

        todasLasCitas = citaDAO.listarProgramadas(idCliente);
        if (todasLasCitas == null) todasLasCitas = new ArrayList<>();
        citasFiltradas = new ArrayList<>(todasLasCitas);

        mascotas = mascotaDAO.listarPorCliente(idCliente);
        servicios = servicioDAO.listar();
        veterinarios = veterinarioDAO.listarV();
    }

    public void aplicarFiltros() {
        citasFiltradas = todasLasCitas.stream()
            .filter(c -> (filtroMascota == null || filtroMascota.isEmpty() || 
                         c.getNombreMascota().toLowerCase().contains(filtroMascota.toLowerCase())))
            .filter(c -> (filtroVeterinario == null || filtroVeterinario.isEmpty() || 
                         c.getNombreVeterinario().toLowerCase().contains(filtroVeterinario.toLowerCase())))
            .collect(Collectors.toList());
    }

    public void registrar() {
        cita.setIdCliente(idCliente);
        boolean ocupado = citaDAO.veterinarioOcupado(cita.getIdVeterinario(), cita.getFechaCita(), cita.getHoraCita());

        if (ocupado) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("El veterinario ya tiene una cita en ese horario."));
            return;
        }

        if (citaDAO.registrar(cita)) {
            try {
                FacesContext.getCurrentInstance().getExternalContext()
                    .redirect(FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath() 
                    + "/faces/cliente/cita_cliente/index.xhtml");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void cancelarCita(int idCita) {
        if (citaDAO.cancelar(idCita)) {
            cargarClienteDesdeSesion();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Cita cancelada correctamente."));
        }
    }

    private void redirigirLogin() {
        try {
            FacesContext ctx = FacesContext.getCurrentInstance();
            ctx.getExternalContext().redirect(ctx.getExternalContext().getRequestContextPath() + "/faces/login.xhtml");
            ctx.responseComplete();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Cita> getCitasProgramadas() { return citasFiltradas; }
    public Cita getCita() { return cita; }
    public List<Mascota> getMascotas() { return mascotas; }
    public List<Servicio> getServicios() { return servicios; }
    public List<Veterinario> getVeterinarios() { return veterinarios; }
    public String getFiltroMascota() { return filtroMascota; }
    public void setFiltroMascota(String filtroMascota) { this.filtroMascota = filtroMascota; }
    public String getFiltroVeterinario() { return filtroVeterinario; }
    public void setFiltroVeterinario(String filtroVeterinario) { this.filtroVeterinario = filtroVeterinario; }
}