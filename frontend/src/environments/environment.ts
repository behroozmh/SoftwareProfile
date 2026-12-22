import type { Environment } from './environment.model';

export type { Environment, SsoSettings } from './environment.model';

export const environment: Environment = {
  production: false,
  apiBaseUrl: '/api',
  security: {
    devMode: true,
    devUser: 'dev-admin',
    devRoles: 'ADMIN',
    storageKey: 'softwareprofile.auth',
  },
  sso: {
    type: 'oauth2-opaque-token',
    authority: 'https://sso.organization.ir',
    authorizationEndpoint: 'https://sso.organization.ir/oauth/authorize',
    clientId: 'software-portfolio-client',
    redirectUri: 'http://localhost:4200/auth/callback',
    scope: 'openid profile email',
    introspectionEndpoint: 'https://sso.organization.ir/oauth/introspect',
  },
  upload: {
    maxSizeMB: 100,
    allowedExtensions: ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'png', 'jpg', 'jpeg', 'vsd', 'vsdx'],
  },
};
