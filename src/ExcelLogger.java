import org.apache.poi.ss.usermodel.*;                              // Apache POI base classes for Excel handling
import org.apache.poi.xssf.usermodel.XSSFWorkbook;                 // Apache POI class for .xlsx files
import java.io.*;                                                  // For File, FileInputStream, FileOutputStream, IOException
import java.text.SimpleDateFormat;                                 // For formatting date/time
import java.util.Date;                                             // For current date/time
import javax.swing.JOptionPane;                                    // For showing pop-up dialogs

public class ExcelLogger {                                         // Main class to handle Excel logging
    private static String lastQRCode = "";                         // Stores last logged QR Code to manage row spacing
    
    private static boolean isFileLocked(File file) {               // Method to check if file is locked
        try (FileOutputStream fos = new FileOutputStream(file, true)) {  // Try opening file in append mode
            return false;                                          // If succeeds → file not locked
        } catch (IOException e) {
            return true;                                           // If exception → file is locked
        }
    }
    
    private static double safeValue(double value) {
    return Double.isNaN(value) ? 0.0 : value;
}


    public static void logResult(String username, String qrCode, String projectName,  // Log individual test results
                                 String tabName, String labelName, double inputVoltage,
                                 double outputVoltage,
                                 double inputCurrent, double outputCurrent,
                                 double outputLDR,double volTol, double curTol,
                                 String status, int tabPassCount, int tabFailCount, String reason) {

        String baseFolder = "Results";                             // Root folder for results
        File resultsDir = new File(baseFolder);                    // Results directory
        if (!resultsDir.exists()) resultsDir.mkdir();              // Create if not exists

        String safeProjectName = projectName.replaceAll("[^a-zA-Z0-9_-]", "_"); // Sanitize project name
        File projectDir = new File(resultsDir, safeProjectName);   // Project-specific directory
        if (!projectDir.exists()) projectDir.mkdir();              // Create if not exists

        String todayDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date()); // Current date
        String fileName = safeProjectName + "_" + todayDate + ".xlsx";            // File name pattern
        File file = new File(projectDir, fileName);                // File object
        
        // ✅ Check if file is locked
        if (file.exists() && isFileLocked(file)) {                 // If file is locked
            JOptionPane.showMessageDialog(null,
                "Please close the Excel file before logging results:\n", // Warning dialog
                "File Locked", JOptionPane.WARNING_MESSAGE);
            return;                                                // Exit without logging
        }

        Workbook workbook;                                         // Excel workbook
        Sheet sheet;                                               // Excel sheet

        try {
            if (file.exists()) {                                   // If file already exists
                FileInputStream fis = new FileInputStream(file);   // Open existing file
                workbook = new XSSFWorkbook(fis);                  // Load workbook
                sheet = workbook.getSheetAt(0);                    // Get first sheet
                fis.close();                                       // Close input stream
            } else {                                               // If file doesn’t exist
                workbook = new XSSFWorkbook();                     // Create new workbook
                sheet = workbook.createSheet("Test Results");      // Create sheet

                // ✅ Create styles
                CellStyle boldStyle   = createStyle(workbook, true,  false, IndexedColors.BLACK.getIndex(), (short)14); // Bold style
                CellStyle italicStyle = createStyle(workbook, false, true,  IndexedColors.BLACK.getIndex(), (short)12); // Italic style
                CellStyle headerStyle = createHeaderStyle(workbook);   // Header style
                CellStyle totalStyle  = createTotalStyle(workbook);    // Totals style

                // ✅ Row 0: Project Name
                Row projectRow = sheet.createRow(0);               // Row 0
                Cell projectCell = projectRow.createCell(0);       // Column A
                projectCell.setCellValue("Project: " + projectName); // Set project name
                projectCell.setCellStyle(boldStyle);               // Apply bold style

                // ✅ Row 1: Date
                Row dateRow = sheet.createRow(1);                  // Row 1
                Cell dateCell = dateRow.createCell(0);             // Column A
                dateCell.setCellValue("Date: " + todayDate);       // Set date
                dateCell.setCellStyle(italicStyle);                // Apply italic style
                
                // ✅ Legend for voltage/current colors
// Row 1 (index 1) for Cornflower Blue
Row legendRow1 = sheet.getRow(0); 
if (legendRow1 == null) legendRow1 = sheet.createRow(1);

Cell blueCell = legendRow1.createCell(3); // Column D
Cell blueLabel = legendRow1.createCell(4); // Column E

CellStyle blueStyle = workbook.createCellStyle();
blueStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
blueStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

blueCell.setCellStyle(blueStyle);
blueCell.setCellValue(" "); // just a colored box
blueLabel.setCellValue(":Less than expected");

// Row 2 (index 2) for Light Yellow
Row legendRow2 = sheet.getRow(1); 
if (legendRow2 == null) legendRow2 = sheet.createRow(2);

Cell yellowCell = legendRow2.createCell(3); // Column D
Cell yellowLabel = legendRow2.createCell(4); // Column E

CellStyle yellowStyle = workbook.createCellStyle();
yellowStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
yellowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

yellowCell.setCellStyle(yellowStyle);
yellowCell.setCellValue(" "); // just a colored box
yellowLabel.setCellValue(":More than expected");

                sheet.createRow(2);                                // Blank row (Row 2)

                // ✅ Row 3: Totals
                Row totalsRow = sheet.createRow(3);                // Row 3
                Cell totalTestsCell  = totalsRow.createCell(0);    // Column A
                Cell totalPassedCell = totalsRow.createCell(1);    // Column B
                Cell totalFailedCell = totalsRow.createCell(2);    // Column C
                totalTestsCell.setCellValue("Total Tests: 0");     // Init totals
                totalPassedCell.setCellValue("Total Passed: 0");
                totalFailedCell.setCellValue("Total Failed: 0");
                totalTestsCell.setCellStyle(totalStyle);           // Apply style
                totalPassedCell.setCellStyle(totalStyle);
                totalFailedCell.setCellStyle(totalStyle);

                sheet.createRow(4);                                // Blank row (Row 4)

                // ✅ Row 5: Headers
                String[] headers = {"Date & Time", "Username", "QR Code", "Lamp Name", "Lamp Function",
                    "Voltage", "Current", "LDR", "Status","Efficiency (%)", "Reason" }; // Header titles

                Row headerRow = sheet.createRow(5);                // Row 5
                for (int i = 0; i < headers.length; i++) {         // Loop through headers
                    Cell cell = headerRow.createCell(i);           // Create cell
                    cell.setCellValue(headers[i]);                 // Set header
                    cell.setCellStyle(headerStyle);                // Apply header style
                }
            }

            // ✅ Find next row
            int lastRow = sheet.getLastRowNum();                   // Last used row
            int newRowIdx = lastRow + 1;                           // Next row index

            if (!lastQRCode.isEmpty() && !lastQRCode.equals(qrCode)) { // If QR code changes
                sheet.createRow(newRowIdx);                        // Insert blank row
                newRowIdx++;                                       // Move to next row
            }
            lastQRCode = qrCode;                                   // Update last QR code

            // ✅ Create data row
            Row row = sheet.createRow(newRowIdx);                  // Create new row
            String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()); // Timestamp

            row.createCell(0).setCellValue(dateTime);              // Date & Time
            row.createCell(1).setCellValue(username);              // Username
            row.createCell(2).setCellValue(qrCode);                // QR Code
            row.createCell(3).setCellValue(tabName);               // Tab name
            row.createCell(4).setCellValue(labelName);             // Label name
           Cell voltageCell = row.createCell(5);                     // Create Voltage cell
voltageCell.setCellValue(safeValue(outputVoltage));                 // Set value

CellStyle voltageStyle = workbook.createCellStyle();      // Create style

double voltageUpperLimit = inputVoltage * (1 + volTol / 100.0);
double voltageLowerLimit = inputVoltage * (1 - volTol / 100.0);

if (outputVoltage > voltageUpperLimit) {
    voltageStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
    voltageStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
} else if (outputVoltage < voltageLowerLimit) {
    voltageStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
    voltageStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
}
// Else: within tolerance → no color
 

voltageCell.setCellStyle(voltageStyle);                   // Apply style


           Cell currentCell = row.createCell(6);                     // Create Voltage cell
currentCell.setCellValue(safeValue(outputCurrent));                 // Set value

CellStyle currentStyle = workbook.createCellStyle();      // Create style

double currentUpperLimit = inputCurrent * (1 + curTol / 100.0);
double currentLowerLimit = inputCurrent * (1 - curTol / 100.0);

if (outputCurrent > currentUpperLimit) {
    currentStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
    currentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
} else if (outputCurrent < currentLowerLimit) {
    currentStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
    currentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
}
// Else: within tolerance → no color

currentCell.setCellStyle(currentStyle); 
            //row.createCell(6).setCellValue(safeValue(outputCurrent));         // Current
            row.createCell(7).setCellValue(safeValue(outputLDR));             // LDR

            Cell statusCell = row.createCell(8);                   // Status cell
            statusCell.setCellValue(status);                       // Set PASS/FAIL
            
            // Efficiency Calculation
double inputPower  = safeValue(inputVoltage) * safeValue(inputCurrent);
double outputPower = safeValue(outputVoltage) * safeValue(outputCurrent);
double efficiency  = (inputPower > 0) ? (outputPower / inputPower) * 100.0 : 0.0;

// Column 10 → Efficiency
row.createCell(9).setCellValue(efficiency);

            row.createCell(10).setCellValue(reason);

            //row.createCell(10).setCellValue(inputCurrent);             // input Current

            // ✅ Status color
            CellStyle statusStyle = workbook.createCellStyle();    // Style for status
            Font statusFont = workbook.createFont();               // Status font
            statusFont.setBold(true);                              // Bold text
            if ("PASS".equalsIgnoreCase(status)) {                 // Green if PASS
                statusStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            } else  {                                               // Red if FAIL
                statusStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            }
            statusStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND); // Solid fill
            statusStyle.setFont(statusFont);                       // Apply font
            statusCell.setCellStyle(statusStyle);                  // Apply style

            // ✅ Update totals
            Row totalsRow = sheet.getRow(3);                       // Totals row
            int totalTests = tabPassCount + tabFailCount;          // Total tests count
            totalsRow.getCell(0).setCellValue("Total Tests: " + totalTests);   // Update totals
            totalsRow.getCell(1).setCellValue("Total Passed: " + tabPassCount);
            totalsRow.getCell(2).setCellValue("Total Failed: " + tabFailCount);
            
            System.out.println("Total Passed: "+tabPassCount);     // Debug output
            System.out.println("Total Failed: "+tabFailCount);

            // ✅ Auto-size columns
            for (int i = 0; i <= 12; i++) {                        // Loop through columns
                sheet.autoSizeColumn(i);                           // Auto fit
            }
           

            // ✅ Save
            FileOutputStream fos = new FileOutputStream(file);     // Write file
            workbook.write(fos);
            fos.close();
            workbook.close();                                      // Close workbook

            System.out.println("Styled data logged to: " + file.getAbsolutePath()); // Debug output
        } catch (Exception e) {
            e.printStackTrace();                                   // Print error
        }
    }

    // ✅ Helper methods for styles
    private static CellStyle createStyle(Workbook wb, boolean bold, boolean italic, short color, short fontHeight) { // Custom style
        CellStyle style = wb.createCellStyle();                    // Create style
        Font font = wb.createFont();                               // Create font
        font.setBold(bold);                                        // Bold
        font.setItalic(italic);                                    // Italic
        font.setColor(color);                                      // Font color
        font.setFontHeightInPoints(fontHeight);                    // Font size
        style.setFont(font);                                       // Apply font
        return style;                                              // Return style
    }

    private static CellStyle createHeaderStyle(Workbook wb) {      // Header style
        CellStyle style = wb.createCellStyle();                    // Create style
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex()); // Background color
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);    // Fill type
        Font font = wb.createFont();                               // Create font
        font.setBold(true);                                        // Bold font
        style.setFont(font);                                       // Apply font
        style.setAlignment(HorizontalAlignment.CENTER);            // Center align
        return style;                                              // Return style
    }

    private static CellStyle createTotalStyle(Workbook wb) {       // Total row style
        CellStyle style = wb.createCellStyle();                    // Create style
        style.setFillForegroundColor(IndexedColors.LIGHT_TURQUOISE.getIndex()); // Background color
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);    // Fill type
        Font font = wb.createFont();                               // Create font
        font.setBold(true);                                        // Bold font
        style.setFont(font);                                       // Apply font
        return style;                                              // Return style
    }
    
   public static void logTabStatus(String projectName, String qrCode, boolean passStatus) { // Logs overall tab status
        String baseFolder = "Results";                            // Root folder
        File resultsDir = new File(baseFolder);                   // Results directory
        if (!resultsDir.exists()) resultsDir.mkdir();             // Create if not exists

        String safeProjectName = projectName.replaceAll("[^a-zA-Z0-9_-]", "_"); // Sanitize project name
        File projectDir = new File(resultsDir, safeProjectName);  // Project directory
        if (!projectDir.exists()) projectDir.mkdir();             // Create if not exists

        String todayDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date()); // Current date
        String fileName = safeProjectName + "_" + todayDate + ".xlsx";            // File name
        File file = new File(projectDir, fileName);              // File object

        try {
            if (!file.exists()) {                                // If file not found
                System.err.println("Excel file does not exist yet. Log individual labels first."); // Warn
                return;                                          // Exit
            }

            FileInputStream fis = new FileInputStream(file);     // Open file
            Workbook workbook = new XSSFWorkbook(fis);           // Load workbook
            Sheet sheet = workbook.getSheetAt(0);                // First sheet
            fis.close();                                         // Close input

            int newRowIdx = sheet.getLastRowNum() + 1;           // New row index
            Row row = sheet.createRow(newRowIdx);                // Create row

            // ✅ Bold style
            CellStyle boldStyle = workbook.createCellStyle();    // Create style
            Font boldFont = workbook.createFont();               // Create font
            boldFont.setBold(true);                              // Bold
            boldStyle.setFont(boldFont);                         // Apply font

            Cell cell0 = row.createCell(0);                      // Column A
            cell0.setCellValue("Lamp Status");                   // Marker
            cell0.setCellStyle(boldStyle);                       // Bold

            Cell cell1 = row.createCell(1);                      // Column B
            cell1.setCellValue("");                              // Blank
            cell1.setCellStyle(boldStyle);                       // Bold

            Cell cell2 = row.createCell(2);                      // Column C
            cell2.setCellValue(qrCode);                          // QR Code
            cell2.setCellStyle(boldStyle);                       // Bold

            Cell statusCell = row.createCell(3);                 // Column D
            statusCell.setCellValue(passStatus ? "PASS" : "FAIL");// PASS/FAIL

            CellStyle statusStyle = workbook.createCellStyle();  // Create style
            Font statusFont = workbook.createFont();             // Create font
            statusFont.setBold(true);                            // Bold
            statusFont.setColor(IndexedColors.WHITE.getIndex()); // White text
            statusStyle.setFont(statusFont);                     // Apply font
            statusStyle.setAlignment(HorizontalAlignment.CENTER);// Center
            statusStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND); // Fill
            statusStyle.setFillForegroundColor(passStatus ? IndexedColors.GREEN.getIndex()
                                                          : IndexedColors.RED.getIndex()); // Color
            statusCell.setCellStyle(statusStyle);                // Apply style

            Row totalsRow = sheet.getRow(3);                     // Totals row
            totalsRow.getCell(0).setCellFormula("\"Total Tests: \" & COUNTIF(A7:A1048576,\"Lamp Status\")"); // Total tests
            totalsRow.getCell(1).setCellFormula("\"Total Passed: \" & COUNTIFS(A7:A1048576,\"Lamp Status\", D7:D1048576,\"PASS\")"); // Total pass
            totalsRow.getCell(2).setCellFormula("\"Total Failed: \" & COUNTIFS(A7:A1048576,\"Lamp Status\", D7:D1048576,\"FAIL\")"); // Total fail

            //for (int i = 0; i <= 3; i++) sheet.autoSizeColumn(i);// Auto size

            FileOutputStream fos = new FileOutputStream(file);   // Save
            workbook.write(fos);
            fos.close();
            workbook.close();                                    // Close

            System.out.println("✅ Tab status logged: " + (passStatus ? "PASS" : "FAIL")); // Debug
        } catch (Exception e) {
            e.printStackTrace();                                 // Error
        }
    }
}