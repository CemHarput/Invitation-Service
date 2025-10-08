CREATE UNIQUE INDEX IF NOT EXISTS uq_inv_org_user_pending
    ON invitation_svc.invitations (organization_id, user_id)
    WHERE status = 'PENDING';