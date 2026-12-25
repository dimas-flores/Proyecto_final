import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';

/** Todas las peticiones pasan por el Gateway. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  get<T>(ruta: string) { return this.http.get<T>(`${environment.apiUrl}/${ruta}`); }
  post<T>(ruta: string, cuerpo: unknown) { return this.http.post<T>(`${environment.apiUrl}/${ruta}`, cuerpo); }
  put<T>(ruta: string, cuerpo: unknown) { return this.http.put<T>(`${environment.apiUrl}/${ruta}`, cuerpo); }
  delete(ruta: string) { return this.http.delete<void>(`${environment.apiUrl}/${ruta}`); }
}
