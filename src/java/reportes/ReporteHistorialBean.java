package reportes;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import dao.HistorialDAO;
import modelo.HistorialClinico;
import java.io.Serializable;
import java.awt.Color;
import java.util.List;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

@ManagedBean
@ViewScoped
public class ReporteHistorialBean implements Serializable {

    private HistorialDAO dao = new HistorialDAO();

    public void descargarPDF(int idMascota, String nombreMascota) {
        try {
            FacesContext faces = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) faces.getExternalContext().getResponse();

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=Historial_" + nombreMascota + ".pdf");

            Document doc = new Document(PageSize.A4, 36, 36, 70, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, response.getOutputStream());

            Image logo = null;
            try {
                String ruta = faces.getExternalContext().getRealPath("/resources/img/logo_luppy.png");
                logo = Image.getInstance(ruta);
            } catch (Exception ex) {
                System.err.println("No se pudo cargar el logo para el PDF");
            }

            writer.setPageEvent(new HeaderFooterPDF(logo));

            doc.open();

            Font tituloFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(76, 175, 80)); 
            Paragraph titulo = new Paragraph("HISTORIAL CLÍNICO", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);

            Font subFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Paragraph sub = new Paragraph("Mascota: " + nombreMascota.toUpperCase(), subFont);
            sub.setAlignment(Element.ALIGN_CENTER);
            doc.add(sub);
            
            doc.add(new Paragraph(" ")); 

            List<HistorialClinico> historial = dao.obtenerPorMascota(idMascota);

            PdfPTable tabla = new PdfPTable(new float[]{1.5f, 2f, 2.5f, 2.5f, 2f}); 
            tabla.setWidthPercentage(100);

            Color headerColor = new Color(76, 175, 80); // Verde
            Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);

            String[] headers = {"FECHA", "MOTIVO", "DIAGNÓSTICO", "TRATAMIENTO", "VETERINARIO"};

            for (String h : headers) {
                PdfPCell celda = new PdfPCell(new Phrase(h, headerFont));
                celda.setBackgroundColor(headerColor);
                celda.setPadding(5);
                celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                tabla.addCell(celda);
            }

            Font contenidoFont = new Font(Font.HELVETICA, 9);

            for (HistorialClinico h : historial) {
                tabla.addCell(new Phrase(h.getFecha().toString(), contenidoFont));
                tabla.addCell(new Phrase(h.getMotivoConsulta(), contenidoFont));
                tabla.addCell(new Phrase(h.getDiagnostico(), contenidoFont));
                tabla.addCell(new Phrase(h.getTratamiento(), contenidoFont));
                tabla.addCell(new Phrase(h.getNombreVeterinario(), contenidoFont));
            }

            doc.add(tabla);
            doc.close();
            faces.responseComplete();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}