import { Injectable, inject } from '@angular/core';
import { KEYCLOAK } from './keycloak.token';
@Injectable({providedIn:'root'})
export class AuthService {
  readonly keycloak=inject(KEYCLOAK);
  get loggedIn(): boolean { return this.keycloak.authenticated ?? false; }
  get username(): string { return this.keycloak.tokenParsed?.['preferred_username'] ?? 'Account'; }
  login(): void { void this.keycloak.login({redirectUri:window.location.origin}); }
  logout(): void { void this.keycloak.logout({redirectUri:window.location.origin}); }
}
