package com.example.employeemanager.service;

import com.example.employeemanager.model.Employee;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Service
public class ExcelImportService {

    private final EmployeeService employeeService;
    private final Validator validator;

    public ExcelImportService(EmployeeService employeeService, Validator validator) {
        this.employeeService = employeeService;
        this.validator = validator;
    }

    @Transactional
    public int importEmployees(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Choose a non-empty .xlsx file to import.");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".xlsx")) {
            throw new IllegalArgumentException("The employee file must be an .xlsx workbook.");
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream())) {
            if (workbook.getNumberOfSheets() == 0 || workbook.getSheetAt(0).getPhysicalNumberOfRows() == 0) {
                throw new IllegalArgumentException("The workbook is empty.");
            }

            var sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            Map<String, Integer> columns = readHeaders(headerRow);
            requireColumns(columns);

            DataFormatter formatter = new DataFormatter();
            int importedCount = 0;
            for (int rowIndex = headerRow.getRowNum() + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlankRow(row, formatter)) {
                    continue;
                }

                Employee employee = new Employee(
                        readCell(row, columns.get("name"), formatter),
                        readCell(row, columns.get("email"), formatter),
                        readCell(row, columns.get("designation"), formatter),
                        readCell(row, columns.get("skills"), formatter));

                Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
                if (!violations.isEmpty()) {
                    TreeSet<String> messages = new TreeSet<>();
                    violations.forEach(violation -> messages.add(violation.getMessage()));
                    throw new IllegalArgumentException("Row " + (rowIndex + 1) + ": " + String.join(" ", messages));
                }

                employeeService.saveOrUpdateByEmail(employee);
                importedCount++;
            }
            return importedCount;
        } catch (IOException | org.apache.poi.openxml4j.exceptions.OLE2NotOfficeXmlFileException exception) {
            throw new IllegalArgumentException("The uploaded file could not be read as a valid .xlsx workbook.");
        }
    }

    private Map<String, Integer> readHeaders(Row headerRow) {
        if (headerRow == null) {
            throw new IllegalArgumentException("The workbook must contain a header row.");
        }
        Map<String, Integer> columns = new HashMap<>();
        DataFormatter formatter = new DataFormatter();
        for (Cell cell : headerRow) {
            String header = formatter.formatCellValue(cell).trim().toLowerCase();
            if (!header.isBlank()) {
                columns.put(header, cell.getColumnIndex());
            }
        }
        return columns;
    }

    private void requireColumns(Map<String, Integer> columns) {
        for (String required : new String[]{"name", "email", "designation", "skills"}) {
            if (!columns.containsKey(required)) {
                throw new IllegalArgumentException("Missing Excel column: " + titleCase(required) + ".");
            }
        }
    }

    private String readCell(Row row, int column, DataFormatter formatter) {
        Cell cell = row.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell).trim().isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String titleCase(String value) {
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
