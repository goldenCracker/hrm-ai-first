INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000007', 'LOGIN_SUCCESS', 'Login success', 'LOW', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'LOGIN_SUCCESS');

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000008', 'LOGIN_FAILURE', 'Login failure', 'MEDIUM', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'LOGIN_FAILURE');

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000009', 'MFA_CHALLENGE_CREATED', 'MFA challenge created', 'LOW', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'MFA_CHALLENGE_CREATED');

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000010', 'MFA_SUCCESS', 'MFA success', 'LOW', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'MFA_SUCCESS');

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000011', 'MFA_FAILURE', 'MFA failure', 'MEDIUM', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'MFA_FAILURE');

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000012', 'MFA_CHALLENGE_EXPIRED', 'MFA challenge expired', 'MEDIUM', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'MFA_CHALLENGE_EXPIRED');

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000013', 'MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT', 'MFA challenge consumed reuse attempt', 'HIGH', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT');

INSERT INTO audit_action_types (id, code, name, severity_level, active, created_at, updated_at)
SELECT '72000000-0000-0000-0000-000000000014', 'LOGIN_ATTEMPTS_LIMIT_REACHED', 'Login attempts limit reached', 'HIGH', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM audit_action_types WHERE code = 'LOGIN_ATTEMPTS_LIMIT_REACHED');
