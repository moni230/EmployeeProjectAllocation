
package com.example.employeemanager.scheduler;

import com.example.employeemanager.service.EmailService;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@DisallowConcurrentExecution
public class UnassignedEmployeeQuartzJob implements Job {

    private static final Logger log =
            LoggerFactory.getLogger(UnassignedEmployeeQuartzJob.class);

    @Autowired
    private EmailService emailService;

    @Override
    public void execute(JobExecutionContext context)
            throws JobExecutionException {

        log.info("======================================");
        log.info("QUARTZ JOB TRIGGERED");
        log.info("Scheduled time: {}", context.getScheduledFireTime());
        log.info("Actual time: {}", context.getFireTime());
        log.info("======================================");

        try {
            emailService.sendWeeklyUnassignedEmployeeReport();

            log.info("QUARTZ JOB EXECUTION COMPLETED");

        } catch (Exception exception) {

            log.error("QUARTZ JOB EXECUTION FAILED", exception);

            throw new JobExecutionException(exception);
        }
    }
}
