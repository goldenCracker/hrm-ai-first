ALTER TABLE auth_mfa_challenges
    DROP CONSTRAINT ck_auth_mfa_challenges_purpose;

ALTER TABLE auth_mfa_challenges
    ADD CONSTRAINT ck_auth_mfa_challenges_purpose
        CHECK (purpose IN ('LOGIN', 'PASSWORD_CHANGE'));
