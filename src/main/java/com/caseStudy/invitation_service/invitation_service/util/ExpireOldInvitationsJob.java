package com.caseStudy.invitation_service.invitation_service.util;


import com.caseStudy.invitation_service.invitation_service.service.InvitationService;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@DisallowConcurrentExecution
public class ExpireOldInvitationsJob implements Job {

    private final InvitationService invitationService;
    private static final Logger log = LoggerFactory.getLogger(ExpireOldInvitationsJob.class);
    public ExpireOldInvitationsJob(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        int affected = invitationService.expireOldPending();
        log.info("Quartz: expired {} pending invitations.", affected);

    }
}
