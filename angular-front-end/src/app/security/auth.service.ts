import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = new Keycloak({
    url: environment.keycloakHost,
    realm: "examen",
    clientId: "order-client"
  });

  // redirige vers la page de login de keycloak si pas authentifie
  init() {
    return this.keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false });
  }

  // renouvelle l'access token s'il expire dans moins de 30 secondes
  async getToken() {
    try {
      await this.keycloak.updateToken(30);
    } catch (e) {
      await this.keycloak.login();
    }
    return this.keycloak.token;
  }

  get username() {
    return this.keycloak.tokenParsed?.['preferred_username'];
  }

  logout() {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
