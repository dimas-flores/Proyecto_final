import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Persona, Transaccion } from '../../models/comercio';
import { Producto } from '../../models/producto';
import { ApiService } from '../../services/api.service';
import { NotificacionService } from '../../services/notificacion.service';
import { exportarPdf } from '../../services/pdf';

interface Item { productoId: number; nombre: string; cantidad: number; precio: number; }

/** Compras y ventas comparten pantalla: la ruta indica cuál. */
@Component({ selector: 'app-transaccion-page', imports: [FormsModule, DatePipe, DecimalPipe], templateUrl: './transaccion-page.html' })
export class TransaccionPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly aviso = inject(NotificacionService);
  readonly ruta: string = inject(ActivatedRoute).snapshot.data['ruta'];
  readonly esCompra = this.ruta === 'compra';
  readonly parte = this.esCompra ? 'proveedor' : 'cliente';
  readonly titulo = this.esCompra ? 'Compras' : 'Ventas';

  readonly personas = signal<Persona[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly historial = signal<Transaccion[]>([]);
  readonly items = signal<Item[]>([]);

  personaId = 0;
  productoId = 0;
  cantidad = 1;
  precio = 0;

  ngOnInit(): void {
    this.api.get<Persona[]>(this.parte).subscribe(data => this.personas.set(data));
    this.api.get<Producto[]>('producto').subscribe(data => this.productos.set(data));
    this.listar();
  }
  listar(): void { this.api.get<Transaccion[]>(this.ruta).subscribe(data => this.historial.set(data)); }
  elegir(): void { this.precio = this.productos().find(p => p.id === this.productoId)?.precio ?? 0; }
  agregar(): void {
    const producto = this.productos().find(p => p.id === this.productoId);
    if (!producto || !Number.isInteger(this.cantidad) || this.cantidad < 1 || !(this.precio > 0)) {
      this.aviso.error('Elija producto, cantidad entera y precio mayor a 0');
      return;
    }
    this.items.update(l => [...l, { productoId: producto.id!, nombre: producto.nombre, cantidad: this.cantidad, precio: this.precio }]);
    this.productoId = 0; this.cantidad = 1; this.precio = 0;
  }
  quitar(i: number): void { this.items.update(l => l.filter((_, n) => n !== i)); }
  total(): number { return this.items().reduce((s, i) => s + i.cantidad * i.precio, 0); }
  registrar(): void {
    if (!this.personaId || !this.items().length) { this.aviso.error(`Elija ${this.parte} y agregue productos`); return; }
    const items = this.items().map(i => ({ productoId: i.productoId, cantidad: i.cantidad, ...(this.esCompra && { precio: i.precio }) }));
    this.api.post(this.ruta, { [`${this.parte}Id`]: this.personaId, items }).subscribe({
      next: () => { this.aviso.exito(`${this.esCompra ? 'Compra' : 'Venta'} registrada`); this.items.set([]); this.personaId = 0; this.listar(); },
      error: () => this.listar(),
    });
  }
  nombre(t: Transaccion): string { return (this.esCompra ? t.proveedor : t.cliente) ?? ''; }
  detalle(t: Transaccion): string { return t.detalles.map(d => `${d.cantidad} x ${d.producto}`).join(', '); }
  pdf(): void {
    const total = this.historial().filter(t => t.estado === 'CONFIRMADA').reduce((s, t) => s + t.total, 0);
    exportarPdf(`Reporte de ${this.titulo}`, ['N°', 'Fecha', this.parte, 'Detalle', 'Total', 'Estado'],
      this.historial().map(t => [t.id, new Date(t.fecha).toLocaleString('es-PE'), this.nombre(t), this.detalle(t), t.total.toFixed(2), t.estado]),
      `Total confirmado: S/ ${total.toFixed(2)}`);
  }
  comprobante(t: Transaccion): void {
    exportarPdf(`${this.esCompra ? 'Compra' : 'Venta'} ${t.id} - ${this.nombre(t)}`, ['Producto', 'Cantidad', 'Precio', 'Importe'],
      t.detalles.map(d => [d.producto, d.cantidad, d.precio.toFixed(2), (d.cantidad * d.precio).toFixed(2)]),
      `Total: S/ ${t.total.toFixed(2)} (${t.estado})`);
  }
}
