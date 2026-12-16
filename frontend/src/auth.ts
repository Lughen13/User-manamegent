import Keycloak from 'keycloak-js';
export const keycloak = new Keycloak({url:import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8080',realm:import.meta.env.VITE_KEYCLOAK_REALM || 'teddit',clientId:import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'teddit-frontend'});
let started: Promise<boolean> | undefined;
export function initAuth(){return started ??= keycloak.init({onLoad:'check-sso',pkceMethod:'S256',checkLoginIframe:false}).catch(()=>false)}
export async function token(){if(!keycloak.authenticated)return undefined;await keycloak.updateToken(30);return keycloak.token}
