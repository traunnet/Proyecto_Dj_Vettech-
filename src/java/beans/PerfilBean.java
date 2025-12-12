package beans;

import dao.UsuarioDAO;
import modelo.Usuario;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.faces.application.FacesMessage;
import java.io.Serializable;

@ManagedBean
@SessionScoped
public class PerfilBean implements Serializable {

    private Usuario usuario;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    @PostConstruct
    public void init() {
        Object id = FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("id_usuario");

        if (id != null) {
            int idUsuario = Integer.parseInt(id.toString());
            this.usuario = usuarioDAO.buscar(idUsuario);
        }
        
        if (this.usuario == null) {
            this.usuario = new Usuario();
        }
    }

    public void actualizarPerfil() {
        try {
            usuarioDAO.actualizar(usuario);
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Perfil actualizado correctamente"));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar"));
        }
    }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}