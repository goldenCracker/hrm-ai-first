CREATE TABLE auth_trusted_devices (
    id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    user_account_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    created_ip VARCHAR(100),
    created_user_agent VARCHAR(500),
    last_used_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE,
    revoked_reason VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_auth_trusted_devices PRIMARY KEY (id),
    CONSTRAINT fk_auth_trusted_devices_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_auth_trusted_devices_user_account FOREIGN KEY (user_account_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_auth_trusted_devices_token_hash_length CHECK (char_length(token_hash) = 64)
);

CREATE INDEX idx_auth_trusted_devices_user_account_id ON auth_trusted_devices (user_account_id);
CREATE INDEX idx_auth_trusted_devices_expires_at ON auth_trusted_devices (expires_at);
CREATE INDEX idx_auth_trusted_devices_revoked_at ON auth_trusted_devices (revoked_at);

INSERT INTO permissions (id, tenant_id, code, name, system_permission, active, created_at, updated_at)
SELECT CAST(seed.id AS UUID), CAST('00000000-0000-0000-0000-000000000001' AS UUID), seed.code, seed.name, TRUE, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM (VALUES
    ('76100000-0000-0000-0000-000000000061', 'PLATFORM.USER_MFA.READ', 'Platform User MFA Read'),
    ('76100000-0000-0000-0000-000000000062', 'PLATFORM.USER_MFA.UPDATE', 'Platform User MFA Update'),
    ('76100000-0000-0000-0000-000000000063', 'PLATFORM.USER_MFA.MANAGE', 'Platform User MFA Manage'),
    ('76200000-0000-0000-0000-000000000106', 'TENANT.USER_MFA.READ', 'Tenant User MFA Read'),
    ('76200000-0000-0000-0000-000000000107', 'TENANT.USER_MFA.UPDATE', 'Tenant User MFA Update'),
    ('76200000-0000-0000-0000-000000000108', 'TENANT.USER_MFA.MANAGE', 'Tenant User MFA Manage')
) AS seed(id, code, name)
WHERE NOT EXISTS (
    SELECT 1
    FROM permissions existing
    WHERE existing.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
      AND existing.code = seed.code
);
