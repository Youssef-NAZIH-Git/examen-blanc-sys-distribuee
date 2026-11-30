import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

// ajoute le JWT dans le header Authorization des requetes vers la gateway
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(environment.backendHost)) return next(req);
  return from(inject(AuthService).getToken()).pipe(
    switchMap(token => next(req.clone({ setHeaders: { Authorization: "Bearer " + token } })))
  );
};
