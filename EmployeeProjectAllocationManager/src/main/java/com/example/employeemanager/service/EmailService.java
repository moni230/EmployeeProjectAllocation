
package com.example.employeemanager.service;

import com.example.employeemanager.model.Employee;
import com.example.employeemanager.repository.EmployeeRepository;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailService.class);

    private final EmployeeRepository employeeRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final UnassignedEmployeePdfService pdfService;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.port:}")
    private String mailPort;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${employee.report.recipient:}")
    private String recipient;

    public EmailService(
            EmployeeRepository employeeRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            UnassignedEmployeePdfService pdfService) {

        this.employeeRepository = employeeRepository;
        this.mailSenderProvider = mailSenderProvider;
        this.pdfService = pdfService;
    }

    public void sendWeeklyUnassignedEmployeeReport() {

        try {

            JavaMailSender mailSender =
                    mailSenderProvider.getIfAvailable();

            if (isBlank(mailHost) || isBlank(mailPort)
                    || isBlank(mailUsername)
                    || isBlank(mailPassword)
                    || isBlank(recipient)
                    || mailSender == null) {

                log.error("SMTP configuration is incomplete.");
                return;
            }

            String sender = validateEmail(mailUsername);
            String receiver = validateEmail(recipient);

            // 1. Retrieve unassigned employees
            List<Employee> employees =
                    employeeRepository.findAllUnassigned();

            log.info("Unassigned employees found: {}",
                    employees.size());

            // 2. Generate PDF report
            byte[] pdfBytes =
                    pdfService.generateReport(employees);

            log.info("PDF report generated successfully.");

            // 3. Create email
            MimeMessage message =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            true,
                            StandardCharsets.UTF_8.name()
                    );

            helper.setFrom(sender);
            helper.setTo(receiver);

            helper.setSubject(
                    "Unassigned Employee Report"
            );

            helper.setText(
                    "Hello,\n\n" +
                            "Please find attached the latest " +
                            "Unassigned Employee Report.\n\n" +
                            "Total unassigned employees: " +
                            employees.size() +
                            "\n\nRegards,\nEmployee Management System"
            );

            // 4. Attach PDF
            helper.addAttachment(
                    "Unassigned_Employees_Report.pdf",
                    new ByteArrayResource(pdfBytes),
                    "application/pdf"
            );

            // 5. Send email
            mailSender.send(message);

            log.info(
                    "SUCCESS: PDF report emailed to {}",
                    receiver
            );

        } catch (Exception exception) {

            log.error(
                    "Failed to generate or send employee PDF report.",
                    exception
            );
        }
    }

    private String validateEmail(String email)
            throws AddressException {

        InternetAddress address =
                new InternetAddress(email.trim(), true);

        address.validate();

        return address.getAddress();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
