import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';
export const authGuard: CanActivateFn = async (_route, state) => {
  const auth=inject(AuthService); const router=inject(Router);
  if(auth.loggedIn) return true;
  await auth.keycloak.login({redirectUri:window.location.origin+state.url});
  return router.parseUrl('/');
};
