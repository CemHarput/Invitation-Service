package com.caseStudy.invitation_service.invitation_service.config;


import com.caseStudy.invitation_service.invitation_service.util.ExpireOldInvitationsJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail expireInvitationsJobDetail() {
        return JobBuilder.newJob(ExpireOldInvitationsJob.class)
                .withIdentity("expireInvitationsJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger expireInvitationsTrigger(JobDetail expireInvitationsJobDetail) {
        // Her gün 03:00'te (Istanbul) çalıştır
        CronScheduleBuilder cron = CronScheduleBuilder
                .cronSchedule("0 0 3 * * ?")
                .inTimeZone(TimeZone.getTimeZone("Europe/Istanbul"))
                .withMisfireHandlingInstructionFireAndProceed();

        return TriggerBuilder.newTrigger()
                .forJob(expireInvitationsJobDetail)
                .withIdentity("expireInvitationsTrigger")
                .withSchedule(cron)
                .build();
    }
}
