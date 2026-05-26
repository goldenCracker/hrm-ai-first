export interface AuthenticatedUser {
  id: string;
  tenantId: string;
  companyProfileId?: string | null;
  email: string;
  firstName?: string | null;
  displayName?: string | null;
  userType: string;
  authorities?: readonly string[];
  permissions?: readonly string[];
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface PasswordResetRequestPayload {
  email: string;
}

export interface PasswordResetRequestResponse {
  accepted: boolean;
}

export interface PasswordResetTokenValidationPayload {
  token: string;
}

export interface PasswordResetTokenValidationResponse {
  valid: boolean;
  expiresAt: string | null;
}

export interface PasswordResetConfirmPayload {
  token: string;
  newPassword: string;
}

export interface PasswordResetConfirmResponse {
  completed: boolean;
}

export interface PasswordChangeEmailOtpResponse {
  method: 'EMAIL_OTP';
  challengeId: string;
  expiresAt: string;
  destinationMasked: string | null;
}

export interface PasswordChangePayload {
  currentPassword: string;
  newPassword: string;
  confirmNewPassword: string;
  otpCode: string;
  challengeId?: string | null;
}

export interface PasswordChangeResponse {
  completed: boolean;
}

export type AuthenticationStatus = 'AUTHENTICATED' | 'MFA_REQUIRED';

export type MfaMethod = 'EMAIL_OTP' | 'TOTP';

export interface MfaMethodOption {
  method: MfaMethod;
  destinationMasked?: string | null;
  recommended: boolean;
}

export interface MfaStatusResponse {
  authenticationMethodCode: string;
  authenticationMethodName: string;
  loginMethod: string;
  mfaRequired: boolean;
  stateConsistent: boolean;
  strongAuthenticationRequired: boolean;
  emailOtpEnabled: boolean;
  appOtpEnabled: boolean;
  totpConfigured: boolean;
  totpConfirmed: boolean;
  canEnableEmailOtp: boolean;
  canDisableEmailOtp: boolean;
  canSetupTotp: boolean;
  canDisableTotp: boolean;
  canRevokeTrustedDevices: boolean;
  trustedDeviceCount: number;
  totpConfirmedAt: string | null;
  mfaResetAt: string | null;
  mfaResetByUserId: string | null;
  mfaResetByEmail: string | null;
}

export interface MfaTotpSetupResponse {
  secret: string;
  provisioningUri: string;
  issuer: string;
  account: string;
  algorithm: string;
  digits: number;
  periodSeconds: number;
}

export interface MfaTotpConfirmResponse {
  confirmed: boolean;
  confirmedAt: string | null;
}

export interface MfaChallenge {
  challengeId: string;
  method: MfaMethod | null;
  availableMethods: readonly MfaMethodOption[];
  expiresAt: string;
  resendAvailableAt?: string | null;
  destinationMasked?: string | null;
}

export interface AuthenticatedLoginResponse {
  status: 'AUTHENTICATED';
  accessToken: string;
  tokenType: 'Bearer';
  expiresIn: number;
  user: AuthenticatedUser;
  mfaChallenge: null;
}

export interface MfaRequiredLoginResponse {
  status: 'MFA_REQUIRED';
  accessToken: null;
  tokenType: null;
  expiresIn: number;
  user: null;
  mfaChallenge: MfaChallenge;
}

export type LoginResponse = AuthenticatedLoginResponse | MfaRequiredLoginResponse;

export function isAuthenticatedLoginResponse(response: LoginResponse): response is AuthenticatedLoginResponse {
  return response.status === 'AUTHENTICATED';
}

export function isMfaRequiredLoginResponse(response: LoginResponse): response is MfaRequiredLoginResponse {
  return response.status === 'MFA_REQUIRED';
}
