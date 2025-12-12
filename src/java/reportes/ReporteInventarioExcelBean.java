package beans;

import dao.InventarioDAO;
import modelo.ProductoInventario;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.List;

@ManagedBean
@RequestScoped
public class ReporteInventarioExcelBean {

    private InventarioDAO inventarioDAO = new InventarioDAO();

    public void generarExcel() {
        try {
            List<ProductoInventario> productos = inventarioDAO.listarTodo();
            Workbook wb = new XSSFWorkbook();
            Sheet sheet = wb.createSheet("Inventario");

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            String[] titulos = {"ID", "Producto", "Categoría", "Precio", "Stock"};

            for (int i = 0; i < titulos.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(titulos[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (ProductoInventario p : productos) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(p.getIdInventario());
                row.createCell(1).setCellValue(p.getNombre());
                row.createCell(2).setCellValue(p.getCategoria());
                row.createCell(3).setCellValue(p.getPrecio());
                row.createCell(4).setCellValue(p.getStock());
            }

            for (int i = 0; i < titulos.length; i++) {
                sheet.autoSizeColumn(i);
            }

            FacesContext fc = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) fc.getExternalContext().getResponse();

            response.reset();
            response.setHeader("Content-Disposition", "attachment; filename=\"inventario_luppy.xlsx\"");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            OutputStream out = response.getOutputStream();
            wb.write(out);
            wb.close();
            out.flush();
            out.close();
            fc.responseComplete();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}