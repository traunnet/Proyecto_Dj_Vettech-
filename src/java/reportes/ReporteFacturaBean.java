package reportes;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import dao.ConnBD;
import java.io.Serializable;
import java.awt.Color;
import java.sql.*;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

@ManagedBean
@ViewScoped
public class ReporteFacturaBean implements Serializable {

    public void generarFactura(int idVenta) {
        if (idVenta == 0) return;
        
        try {
            FacesContext faces = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) faces.getExternalContext().getResponse();

            // Limpiar la respuesta para asegurar que solo vaya el PDF
            response.reset();
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=Factura_Luppy_" + idVenta + ".pdf");

            Document doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, response.getOutputStream());
            
            doc.open();

            Font boldFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(76, 175, 80));
            Font normalFont = new Font(Font.HELVETICA, 10);
            Font headTableFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);

            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);
            header.setWidths(new float[]{1, 2});
            header.getDefaultCell().setBorder(Rectangle.NO_BORDER);

            try {
                String ruta = faces.getExternalContext().getRealPath("/resources/img/logo_luppy.png");
                Image img = Image.getInstance(ruta);
                img.scaleToFit(100, 100);
                header.addCell(img);
            } catch (Exception e) {
                header.addCell(new Phrase("LUPPY PET", titleFont));
            }

            PdfPCell empresaInfo = new PdfPCell();
            empresaInfo.setBorder(Rectangle.NO_BORDER);
            empresaInfo.setHorizontalAlignment(Element.ALIGN_RIGHT);
            empresaInfo.addElement(new Paragraph("LUPPY VETERINARIA S.A.S", boldFont));
            empresaInfo.addElement(new Paragraph("NIT: 900.123.456-7", normalFont));
            empresaInfo.addElement(new Paragraph("Factura No: " + idVenta, boldFont));
            header.addCell(empresaInfo);
            doc.add(header);

            doc.add(new Paragraph("\n"));

            String sqlInfo = "SELECT u.nombre, u.apellido, u.correo, v.fecha_venta, v.total " +
                             "FROM ventas v JOIN usuario u ON v.id_cliente = u.id_usuario " +
                             "WHERE v.id_venta = ?";
            
            try (Connection con = ConnBD.conectar();
                 PreparedStatement ps = con.prepareStatement(sqlInfo)) {
                
                ps.setInt(1, idVenta);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    doc.add(new Paragraph("CLIENTE: " + rs.getString("nombre") + " " + rs.getString("apellido"), boldFont));
                    doc.add(new Paragraph("CORREO: " + rs.getString("correo"), normalFont));
                    doc.add(new Paragraph("FECHA: " + rs.getTimestamp("fecha_venta"), normalFont));
                    doc.add(new Paragraph("\n"));
                    
                    PdfPTable tabla = new PdfPTable(4);
                    tabla.setWidthPercentage(100);
                    tabla.setWidths(new float[]{4, 1, 2, 2});
                    
                    String[] headers = {"Producto", "Cant.", "P. Unitario", "Subtotal"};
                    for (String h : headers) {
                        PdfPCell c = new PdfPCell(new Phrase(h, headTableFont));
                        c.setBackgroundColor(new Color(76, 175, 80));
                        c.setHorizontalAlignment(Element.ALIGN_CENTER);
                        c.setPadding(5);
                        tabla.addCell(c);
                    }

                    String sqlDetalle = "SELECT p.nombre_producto, dv.cantidad, dv.precio_unitario " +
                                       "FROM detalle_venta dv " +
                                       "JOIN inventario i ON dv.id_inventario = i.id_inventario " +
                                       "JOIN tipo_producto p ON i.id_tipo_producto = p.id_tipo_producto " +
                                       "WHERE dv.id_venta = ?";
                    
                    try (PreparedStatement psD = con.prepareStatement(sqlDetalle)) {
                        psD.setInt(1, idVenta);
                        ResultSet rsD = psD.executeQuery();
                        
                        while (rsD.next()) {
                            double precio = rsD.getDouble("precio_unitario");
                            int cant = rsD.getInt("cantidad");
                            double subtotal = precio * cant;

                            tabla.addCell(new PdfPCell(new Phrase(rsD.getString("nombre_producto"), normalFont)));
                            
                            PdfPCell cCant = new PdfPCell(new Phrase(String.valueOf(cant), normalFont));
                            cCant.setHorizontalAlignment(Element.ALIGN_CENTER);
                            tabla.addCell(cCant);

                            PdfPCell cPre = new PdfPCell(new Phrase("$ " + String.format("%.2f", precio), normalFont));
                            cPre.setHorizontalAlignment(Element.ALIGN_RIGHT);
                            tabla.addCell(cPre);

                            PdfPCell cSub = new PdfPCell(new Phrase("$ " + String.format("%.2f", subtotal), normalFont));
                            cSub.setHorizontalAlignment(Element.ALIGN_RIGHT);
                            tabla.addCell(cSub);
                        }
                    }
                    doc.add(tabla);
                    
                    PdfPTable tablaTotal = new PdfPTable(1);
                    tablaTotal.setWidthPercentage(100);
                    PdfPCell celdaTotal = new PdfPCell(new Phrase("TOTAL PAGADO: $ " + String.format("%.2f", rs.getDouble("total")), titleFont));
                    celdaTotal.setBorder(Rectangle.NO_BORDER);
                    celdaTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    celdaTotal.setPaddingTop(15);
                    tablaTotal.addCell(celdaTotal);
                    doc.add(tablaTotal);
                }
            }

            doc.add(new Paragraph("\n\nGracias por confiar en Luppy.", normalFont));
            doc.close();
            
            // Finalizar la respuesta de JSF correctamente
            faces.responseComplete();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}