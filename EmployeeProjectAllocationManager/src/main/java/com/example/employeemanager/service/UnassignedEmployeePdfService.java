
package com.example.employeemanager.service;

import com.example.employeemanager.model.Employee;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class UnassignedEmployeePdfService {

    public byte[] generateReport(List<Employee> employees) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        Document document = new Document(
                PageSize.A4.rotate(), 35, 35, 35, 35
        );

        try {
            PdfWriter.getInstance(document, output);
            document.open();

            // Title font
            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    20,
                    new Color(31, 78, 121)
            );

            // Normal font
            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA,
                    10,
                    Color.BLACK
            );

            // Report title
            Paragraph title = new Paragraph(
                    "UNASSIGNED EMPLOYEE REPORT",
                    titleFont
            );

            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(15);

            document.add(title);

            // Report generation date
            String date = LocalDateTime.now(
                    ZoneId.of("Asia/Kolkata")
            ).format(
                    DateTimeFormatter.ofPattern(
                            "dd MMM yyyy, hh:mm a"
                    )
            );

            document.add(new Paragraph(
                    "Generated Date: " + date,
                    normalFont
            ));

            // Total employees
            document.add(new Paragraph(
                    "Total Unassigned Employees: " + employees.size(),
                    normalFont
            ));

            document.add(new Paragraph(" "));

            if (employees.isEmpty()) {

                document.add(new Paragraph(
                        "There are currently no unassigned employees.",
                        normalFont
                ));

            } else {

                // Employee details table
                PdfPTable table = new PdfPTable(5);

                table.setWidthPercentage(100);

                table.setWidths(new float[]{
                        0.8f, 1.5f, 2.2f, 1.5f, 2.5f
                });

                table.setHeaderRows(1);

                addHeader(table, "Employee ID");
                addHeader(table, "Name");
                addHeader(table, "Email");
                addHeader(table, "Designation");
                addHeader(table, "Skills");

                int row = 0;

                for (Employee employee : employees) {

                    Color background = row++ % 2 == 0
                            ? new Color(240, 245, 250)
                            : Color.WHITE;

                    addCell(
                            table,
                            String.valueOf(employee.getId()),
                            background
                    );

                    addCell(
                            table,
                            employee.getName(),
                            background
                    );

                    addCell(
                            table,
                            employee.getEmail(),
                            background
                    );

                    addCell(
                            table,
                            employee.getDesignation(),
                            background
                    );

                    addCell(
                            table,
                            employee.getSkills(),
                            background
                    );
                }

                document.add(table);
            }

            document.close();

            return output.toByteArray();

        } catch (Exception exception) {

            if (document.isOpen()) {
                document.close();
            }

            throw new RuntimeException(
                    "Failed to generate employee PDF report",
                    exception
            );
        }
    }

    // Table header
    private void addHeader(PdfPTable table, String value) {

        Font font = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                10,
                Color.WHITE
        );

        PdfPCell cell = new PdfPCell(
                new Phrase(value, font)
        );

        cell.setBackgroundColor(
                new Color(31, 78, 121)
        );

        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        table.addCell(cell);
    }

    // Table data cells
    private void addCell(
            PdfPTable table,
            String value,
            Color background) {

        Font font = FontFactory.getFont(
                FontFactory.HELVETICA,
                9,
                Color.BLACK
        );

        PdfPCell cell = new PdfPCell(
                new Phrase(value == null ? "-" : value, font)
        );

        cell.setPadding(7);
        cell.setBackgroundColor(background);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        table.addCell(cell);
    }
}
