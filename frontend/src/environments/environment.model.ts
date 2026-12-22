export interface SsoSettings {
  type: 'oauth2-opaque-token';
  authority: string;
  authorizationEndpoint: string;
  clientId: string;
  redirectUri: string;
  scope: string;
  introspectionEndpoint: string;
}

export interface Environment {
  production: boolean;
  apiBaseUrl: string;
  security: {
    devMode: boolean;
    devUser: string;
    devRoles: string;
    storageKey: string;
  };
  sso: SsoSettings;
  upload: {
    maxSizeMB: number;
    allowedExtensions: string[];
  };
}
