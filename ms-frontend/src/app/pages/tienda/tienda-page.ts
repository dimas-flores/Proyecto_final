import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { Stock } from '../../models/comercio';
import { ApiService } from '../../services/api.service';
import { IdiomaService } from '../../services/idioma.service';
import { Categoria } from '../../models/categoria';
import { Producto } from '../../models/producto';
import { CarritoService } from '../../services/carrito.service';
import { CategoriaService } from '../../services/categoria.service';
import { NotificacionService } from '../../services/notificacion.service';
import { ProductoService } from '../../services/producto.service';

@Component({ selector: 'app-tienda-page', imports: [FormsModule, DecimalPipe, RouterLink], templateUrl: './tienda-page.html' })
export class TiendaPage implements OnInit {
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly carrito = inject(CarritoService);
  private readonly aviso = inject(NotificacionService);
  readonly productos = signal<Producto[]>([]);
  readonly categorias = signal<Categoria[]>([]);
  readonly busqueda = signal('');
  readonly categoriaId = signal(0);
  readonly i = inject(IdiomaService);
  private readonly api = inject(ApiService);
  readonly stocks = signal<Stock[]>([]);
  readonly especie = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('especie') ?? '');
  readonly visibles = computed(() => this.productos().filter(p =>
    p.nombre.toLowerCase().includes(this.busqueda().trim().toLowerCase()) &&
    (!this.categoriaId() || p.categoriaId === this.categoriaId()) &&
    (!this.especie() || p.especie === this.especie())));

  stock(id?: number): number { return this.stocks().find(s => s.productoId === id)?.cantidad ?? 0; }
  ngOnInit(): void {
    this.api.get<Stock[]>('inventario').subscribe(d => this.stocks.set(d));
    this.productoService.listar().subscribe(data => this.productos.set(data));
    this.categoriaService.listar().subscribe(data => this.categorias.set(data));
  }
  agregar(p: Producto): void { this.carrito.agregar(p); this.aviso.exito(`${p.nombre} agregado al carrito`); }
}
