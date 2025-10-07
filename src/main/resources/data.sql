CREATE SCHEMA IF NOT EXISTS inv_svc;


CREATE UNIQUE INDEX IF NOT EXISTS uq_inv_org_user_pending
    ON invitations (organization_id, user_id)
    WHERE status = 'PENDING';
