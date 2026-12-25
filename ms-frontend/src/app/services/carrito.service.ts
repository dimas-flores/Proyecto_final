import { Injectable, computed, signal } from '@angular/core';
import { Producto } from '../models/producto';

export interface Linea { id: number; nombre: string; precio: number; cantidad: number; }

/** El carrito vive en el navegador: el backend todavía no tiene un microservicio de ventas. */
@Injectable({ providedIn: 'root' })
export class CarritoService {
  readonly lineas = signal<Linea[]>(this.leer());
  readonly unidades = computed(() => this.lineas().reduce((s, l) => s + l.cantidad, 0));
  readonly total = computed(() => this.lineas().reduce((s, l) => s + l.cantidad * l.precio, 0));

  agregar(p: Producto): void {
    const actual = this.lineas().find(l => l.id === p.id);
    if (actual) this.cambiar(actual.id, actual.cantidad + 1);
    else this.guardar([...this.lineas(), { id: p.id!, nombre: p.nombre, precio: p.precio, cantidad: 1 }]);
  }
  cambiar(id: number, cantidad: number): void {
    this.guardar(this.lineas().flatMap(l => l.id !== id ? [l] : cantidad > 0 ? [{ ...l, cantidad }] : []));
  }
  vaciar(): void { this.guardar([]); }

  private guardar(lineas: Linea[]): void {
    this.lineas.set(lineas);
    try { localStorage.setItem('carrito', JSON.stringify(lineas)); } catch { /* sin almacenamiento */ }
  }
  private leer(): Linea[] {
    try { return JSON.parse(localStorage.getItem('carrito') ?? '[]'); } catch { return []; }
  }
}
