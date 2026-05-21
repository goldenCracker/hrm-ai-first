export interface AuthenticatedUser {
  id: string;
  tenantId: string;
  companyProfileId?: string | null;
  email: string;
  userType: string;
  authorities?: readonly string[];
  permissions?: readonly string[];
}

export interface LoginRequest {
  email: string;
  password: string;
}

export type AuthenticationStatus = 'AUTHENTICATED' | 'MFA_REQUIRED';

export type MfaMethod = 'EMAIL_OTP' | 'TOTP';

export interface MfaChallenge {
  challengeId: string;
  method: MfaMethod;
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
