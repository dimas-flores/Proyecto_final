import { Component, OnInit, inject, signal } from '@angular/core';
import { Stock } from '../../models/comercio';
import { Producto } from '../../models/producto';
import { ApiService } from '../../services/api.service';
import { exportarPdf } from '../../services/pdf';

@Component({ selector: 'app-inventario-page', templateUrl: './inventario-page.html' })
export class InventarioPage implements OnInit {
  private readonly api = inject(ApiService);
  readonly stocks = signal<Stock[]>([]);
  readonly productos = signal<Producto[]>([]);

  ngOnInit(): void {
    this.api.get<Producto[]>('producto').subscribe(data => this.productos.set(data));
    this.api.get<Stock[]>('inventario').subscribe(data => this.stocks.set(data));
  }
  stock(id?: number): number { return this.stocks().find(s => s.productoId === id)?.cantidad ?? 0; }
  pdf(): void {
    exportarPdf('Reporte de Inventario', ['ID', 'Producto', 'Stock'], this.productos().map(p => [p.id!, p.nombre, this.stock(p.id)]));
  }
}
