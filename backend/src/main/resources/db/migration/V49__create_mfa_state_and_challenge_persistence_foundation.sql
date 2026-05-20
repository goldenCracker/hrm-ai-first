ALTER TABLE user_accounts ADD COLUMN totp_secret_encrypted VARCHAR(512);
ALTER TABLE user_accounts ADD COLUMN totp_secret_key_version INTEGER;
ALTER TABLE user_accounts ADD COLUMN totp_confirmed_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN last_totp_time_step_used BIGINT;
ALTER TABLE user_accounts ADD COLUMN mfa_reset_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN mfa_reset_by UUID;

ALTER TABLE user_accounts
    ADD CONSTRAINT fk_user_accounts_mfa_reset_by FOREIGN KEY (mfa_reset_by) REFERENCES user_accounts (id);

ALTER TABLE user_accounts
    ADD CONSTRAINT ck_user_accounts_totp_secret_key_version
        CHECK (totp_secret_key_version IS NULL OR totp_secret_key_version >= 1);

ALTER TABLE user_accounts
    ADD CONSTRAINT ck_user_accounts_last_totp_time_step_used
        CHECK (last_totp_time_step_used IS NULL OR last_totp_time_step_used >= 0);

CREATE INDEX idx_user_accounts_mfa_reset_by ON user_accounts (mfa_reset_by);

CREATE TABLE auth_mfa_challenges (
    id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    user_account_id UUID NOT NULL,
    challenge_type VARCHAR(50) NOT NULL,
    purpose VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    otp_code_verifier VARCHAR(255),
    attempt_count INTEGER NOT NULL DEFAULT 0,
    max_attempts INTEGER NOT NULL DEFAULT 1,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    resend_count INTEGER NOT NULL DEFAULT 0,
    last_sent_at TIMESTAMP WITH TIME ZONE,
    verified_at TIMESTAMP WITH TIME ZONE,
    consumed_at TIMESTAMP WITH TIME ZONE,
    invalidated_at TIMESTAMP WITH TIME ZONE,
    created_ip VARCHAR(100),
    created_user_agent VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_auth_mfa_challenges PRIMARY KEY (id),
    CONSTRAINT fk_auth_mfa_challenges_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_auth_mfa_challenges_user_account FOREIGN KEY (user_account_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_auth_mfa_challenges_type CHECK (challenge_type IN ('EMAIL_OTP', 'TOTP')),
    CONSTRAINT ck_auth_mfa_challenges_purpose CHECK (purpose IN ('LOGIN')),
    CONSTRAINT ck_auth_mfa_challenges_status CHECK (status IN ('PENDING', 'VERIFIED', 'CONSUMED', 'EXPIRED', 'CANCELLED')),
    CONSTRAINT ck_auth_mfa_challenges_attempt_count CHECK (attempt_count >= 0),
    CONSTRAINT ck_auth_mfa_challenges_max_attempts CHECK (max_attempts >= 1),
    CONSTRAINT ck_auth_mfa_challenges_resend_count CHECK (resend_count >= 0)
);

CREATE INDEX idx_auth_mfa_challenges_tenant_id ON auth_mfa_challenges (tenant_id);
CREATE INDEX idx_auth_mfa_challenges_user_account_id ON auth_mfa_challenges (user_account_id);
CREATE INDEX idx_auth_mfa_challenges_status ON auth_mfa_challenges (status);
CREATE INDEX idx_auth_mfa_challenges_expires_at ON auth_mfa_challenges (expires_at);
