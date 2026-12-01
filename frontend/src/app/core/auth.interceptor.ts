import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { KEYCLOAK } from './keycloak.token';
export const authInterceptor: HttpInterceptorFn = (request,next) => {
  const keycloak=inject(KEYCLOAK);
  if(!request.url.startsWith('http://localhost:8080/api/') || !keycloak.authenticated) return next(request);
  return from(keycloak.updateToken(20)).pipe(switchMap(()=>next(request.clone({setHeaders:{Authorization:`Bearer ${keycloak.token}`}}))));
};
