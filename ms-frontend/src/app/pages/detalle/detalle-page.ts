import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Stock } from '../../models/comercio';
import { Producto } from '../../models/producto';
import { NEGOCIO } from '../../negocio';
import { ApiService } from '../../services/api.service';
import { CarritoService } from '../../services/carrito.service';
import { IdiomaService } from '../../services/idioma.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({ selector: 'app-detalle-page', imports: [DecimalPipe, RouterLink], templateUrl: './detalle-page.html' })
export class DetallePage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly carrito = inject(CarritoService);
  private readonly aviso = inject(NotificacionService);
  private readonly id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  readonly i = inject(IdiomaService);
  readonly producto = signal<Producto | null>(null);
  readonly stock = signal(0);

  ngOnInit(): void {
    this.api.get<Producto>(`producto/${this.id}`).subscribe(p => this.producto.set(p));
    this.api.get<Stock[]>('inventario').subscribe(d => this.stock.set(d.find(s => s.productoId === this.id)?.cantidad ?? 0));
  }
  agregar(p: Producto): void { this.carrito.agregar(p); this.aviso.exito(`${p.nombre} agregado al carrito`); }
  consulta(p: Producto): string { return `${NEGOCIO.whatsapp}?text=${encodeURIComponent('Hola, quiero consultar por ' + p.nombre)}`; }
}
