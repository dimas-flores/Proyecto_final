import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Detalle } from '../../models/comercio';
import { ApiService } from '../../services/api.service';
import { NotificacionService } from '../../services/notificacion.service';

export interface Pedido { id: number; nombre: string; documento: string; telefono: string; fecha: string; total: number; estado: string; detalles: Detalle[]; }

@Component({ selector: 'app-pedidos-page', imports: [DatePipe, DecimalPipe], templateUrl: './pedidos-page.html' })
export class PedidosPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly aviso = inject(NotificacionService);
  readonly pedidos = signal<Pedido[]>([]);

  ngOnInit(): void { this.listar(); }
  listar(): void { this.api.get<Pedido[]>('pedido').subscribe(d => this.pedidos.set(d)); }
  atender(p: Pedido): void {
    this.api.post(`pedido/${p.id}/atender`, {}).subscribe({ next: () => { this.aviso.exito('Pedido convertido en venta'); this.listar(); }, error: () => this.listar() });
  }
}
