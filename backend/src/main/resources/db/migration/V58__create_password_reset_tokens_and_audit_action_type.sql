CREATE TABLE auth_password_reset_tokens (
    id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    user_account_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    consumed_at TIMESTAMP WITH TIME ZONE,
    invalidated_at TIMESTAMP WITH TIME ZONE,
    requested_ip VARCHAR(100),
    requested_user_agent VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_auth_password_reset_tokens PRIMARY KEY (id),
    CONSTRAINT fk_auth_password_reset_tokens_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_auth_password_reset_tokens_user_account FOREIGN KEY (user_account_id) REFERENCES user_accounts (id),
    CONSTRAINT uq_auth_password_reset_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_auth_password_reset_tokens_token_hash_length CHECK (char_length(token_hash) = 64)
);

CREATE INDEX idx_auth_password_reset_tokens_user_account_id ON auth_password_reset_tokens (user_account_id);
CREATE INDEX idx_auth_password_reset_tokens_expires_at ON auth_password_reset_tokens (expires_at);
CREATE INDEX idx_auth_password_reset_tokens_consumed_at ON auth_password_reset_tokens (consumed_at);
CREATE INDEX idx_auth_password_reset_tokens_invalidated_at ON auth_password_reset_tokens (invalidated_at);

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000015', 'PASSWORD_RESET', 'Password reset', 'MEDIUM', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'PASSWORD_RESET');
