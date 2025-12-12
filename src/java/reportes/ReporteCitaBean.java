package reportes;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import modelo.Cita;
import java.io.Serializable;
import java.awt.Color;
import java.util.List;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

@ManagedBean
@ViewScoped
public class ReporteCitaBean implements Serializable {

    public void descargarPDF(List<Cita> citas, String nombreCliente) {
        try {
            FacesContext faces = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) faces.getExternalContext().getResponse();

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=Reporte_Citas_Luppy.pdf");

            Document doc = new Document(PageSize.A4, 36, 36, 30, 30);
            PdfWriter.getInstance(doc, response.getOutputStream());

            doc.open();

            // Encabezado
            Font tituloFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(76, 175, 80)); 
            Paragraph titulo = new Paragraph("REPORTE DE CITAS - LUPPY", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);

            doc.add(new Paragraph("Cliente: " + nombreCliente, new Font(Font.HELVETICA, 12)));
            doc.add(new Paragraph(" ")); 

            // Tabla
            PdfPTable tabla = new PdfPTable(new float[]{2f, 2.5f, 2.5f, 2f, 1.5f}); 
            tabla.setWidthPercentage(100);

            String[] headers = {"MASCOTA", "SERVICIO", "VETERINARIO", "FECHA", "HORA"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE)));
                cell.setBackgroundColor(new Color(76, 175, 80));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                tabla.addCell(cell);
            }

            for (Cita c : citas) {
                tabla.addCell(new Phrase(c.getNombreMascota(), new Font(Font.HELVETICA, 9)));
                tabla.addCell(new Phrase(c.getNombreServicio(), new Font(Font.HELVETICA, 9)));
                tabla.addCell(new Phrase(c.getNombreVeterinario(), new Font(Font.HELVETICA, 9)));
                tabla.addCell(new Phrase(c.getFechaCita().toString(), new Font(Font.HELVETICA, 9)));
                tabla.addCell(new Phrase(c.getHoraCita(), new Font(Font.HELVETICA, 9)));
            }

            doc.add(tabla);
            doc.close();
            faces.responseComplete();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}