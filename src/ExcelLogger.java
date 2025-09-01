import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExcelLogger {
    private static final String FILE_PATH = "TestResults.xlsx";

    public static void logResult(String username, String qrCode, String projectName,
                             String tabName, String labelName,
                             double inputVoltage, double outputVoltage,
                             double inputCurrent, double outputCurrent,
                             double inputLDR, double outputLDR,
                             String status, int tabPassCount, int tabFailCount) {
    File file = new File(FILE_PATH);
    Workbook workbook;
    Sheet sheet;

    try {
        if (file.exists()) {
            FileInputStream fis = new FileInputStream(file);
            workbook = new XSSFWorkbook(fis);
            sheet = workbook.getSheetAt(0);
            fis.close();
        } else {
            workbook = new XSSFWorkbook();
            sheet = workbook.createSheet("Test Results");
            String[] headers = {"Date&Time", "Username", "QR Code", "Project", "Tab", "Label",
                    "Input Voltage", "Output Voltage", "Input Current", "Output Current",
                    "Input LDR", "Output LDR", "Status", "Total Passed", "Total Failed"};

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
        }

        int rowCount = sheet.getLastRowNum() + 1;
        Row row = sheet.createRow(rowCount);

        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        row.createCell(0).setCellValue(dateTime);
        row.createCell(1).setCellValue(username);
        row.createCell(2).setCellValue(qrCode);
        row.createCell(3).setCellValue(projectName);
        row.createCell(4).setCellValue(tabName);
        row.createCell(5).setCellValue(labelName);
        row.createCell(6).setCellValue(inputVoltage);
        row.createCell(7).setCellValue(outputVoltage);
        row.createCell(8).setCellValue(inputCurrent);
        row.createCell(9).setCellValue(outputCurrent);
        row.createCell(10).setCellValue(inputLDR);
        row.createCell(11).setCellValue(outputLDR);
        row.createCell(12).setCellValue(status);
        row.createCell(13).setCellValue(tabPassCount);
        row.createCell(14).setCellValue(tabFailCount);

        FileOutputStream fos = new FileOutputStream(FILE_PATH);
        workbook.write(fos);
        fos.close();
        workbook.close();

        System.out.println("✅ Excel log updated with totals.");
    } catch (Exception e) {
        e.printStackTrace();
    }
}

}
