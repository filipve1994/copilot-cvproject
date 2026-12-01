import Keycloak from 'keycloak-js';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';
import { KEYCLOAK } from './app/core/keycloak.token';
import { authInterceptor } from './app/core/auth.interceptor';

async function start(): Promise<void> {
  const keycloak = new Keycloak({ url: 'http://localhost:8081', realm: 'cv-studio', clientId: 'cv-studio-frontend' });
  try { await keycloak.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false }); }
  catch (error) { console.warn('Keycloak unavailable. Public pages remain available.', error); }
  await bootstrapApplication(AppComponent, { providers: [provideRouter(routes), provideHttpClient(withInterceptors([authInterceptor])), { provide: KEYCLOAK, useValue: keycloak }] });
}
void start();
