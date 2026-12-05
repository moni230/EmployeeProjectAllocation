package com.example.employeemanager.configuration;
import com.example.employeemanager.scheduler.UnassignedEmployeeQuartzJob;
import org.quartz.DateBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.spi.TriggerFiredBundle;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.boot.autoconfigure.quartz.SchedulerFactoryBeanCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;

@Configuration
public class QuartzConfiguration {

    @Bean
    public JobDetail unassignedEmployeeReportJobDetail() {

        return JobBuilder.newJob(UnassignedEmployeeQuartzJob.class)
                .withIdentity("unassignedEmployeeReportJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger unassignedEmployeeReportTrigger(
            JobDetail unassignedEmployeeReportJobDetail) {

        return TriggerBuilder.newTrigger()
                .forJob(unassignedEmployeeReportJobDetail)
                .withIdentity("unassignedEmployeeReportTrigger")
                .startAt(DateBuilder.futureDate(
                        5,
                        DateBuilder.IntervalUnit.SECOND
                ))
                .build();
    }

    @Bean
    public SchedulerFactoryBeanCustomizer quartzJobFactoryCustomizer(
            AutowireCapableBeanFactory beanFactory) {

        return schedulerFactory ->
                schedulerFactory.setJobFactory(
                        new SpringBeanJobFactory() {

                            @Override
                            protected Object createJobInstance(
                                    TriggerFiredBundle bundle) throws Exception {

                                Object job = super.createJobInstance(bundle);

                                beanFactory.autowireBean(job);

                                return job;
                            }
                        });
    }
}