import { HttpInterceptorFn } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export interface Sesion { token: string; nombre: string; rol: 'ADMIN' | 'CLIENTE'; }

@Injectable({ providedIn: 'root' })
export class SesionService {
  readonly sesion = signal<Sesion | null>(this.leer());
  readonly admin = computed(() => this.sesion()?.rol === 'ADMIN');

  entrar(s: Sesion): void { this.sesion.set(s); try { sessionStorage.setItem('sesion', JSON.stringify(s)); } catch { /* sin almacenamiento */ } }
  salir(): void { this.sesion.set(null); try { sessionStorage.removeItem('sesion'); } catch { /* sin almacenamiento */ } }
  private leer(): Sesion | null { try { return JSON.parse(sessionStorage.getItem('sesion') ?? 'null'); } catch { return null; } }
}

export const sesionInterceptor: HttpInterceptorFn = (req, next) => {
  const token = inject(SesionService).sesion()?.token;
  return next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req);
};

/** El gateway es quien protege los datos; esto solo evita mostrar pantallas que no servirían. */
export const soloAdmin: CanActivateFn = () => inject(SesionService).admin() || inject(Router).parseUrl('/cuenta');
