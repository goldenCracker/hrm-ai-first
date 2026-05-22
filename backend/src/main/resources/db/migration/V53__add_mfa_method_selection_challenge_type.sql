ALTER TABLE auth_mfa_challenges
    DROP CONSTRAINT ck_auth_mfa_challenges_type;

ALTER TABLE auth_mfa_challenges
    ADD CONSTRAINT ck_auth_mfa_challenges_type
        CHECK (challenge_type IN ('EMAIL_OTP', 'TOTP', 'METHOD_SELECTION'));
