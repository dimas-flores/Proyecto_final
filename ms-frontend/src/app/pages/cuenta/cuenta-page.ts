import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { IdiomaService } from '../../services/idioma.service';
import { NotificacionService } from '../../services/notificacion.service';
import { Sesion, SesionService } from '../../services/sesion.service';
import { Pedido } from '../pedidos/pedidos-page';

@Component({ selector: 'app-cuenta-page', imports: [FormsModule, DatePipe, DecimalPipe], templateUrl: './cuenta-page.html' })
export class CuentaPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly aviso = inject(NotificacionService);
  readonly sesion = inject(SesionService);
  readonly i = inject(IdiomaService);
  readonly nuevo = signal(false);
  readonly pedidos = signal<Pedido[]>([]);
  nombre = ''; correo = ''; clave = '';

  ngOnInit(): void { this.listar(); }
  listar(): void { if (this.sesion.sesion()) this.api.get<Pedido[]>('pedido/mios').subscribe(d => this.pedidos.set(d)); }
  enviar(): void {
    if (!this.correo || this.clave.length < (this.nuevo() ? 8 : 1) || (this.nuevo() && !this.nombre.trim())) {
      this.aviso.error(this.i.t('Complete los datos (contraseña de 8 caracteres o más)', 'Fill in all fields (password of 8+ characters)'));
      return;
    }
    const datos = { nombre: this.nombre, correo: this.correo, clave: this.clave };
    this.api.post<Sesion>(this.nuevo() ? 'auth/registro' : 'auth/login', datos).subscribe(s => { this.sesion.entrar(s); this.clave = ''; this.listar(); });
  }
  salir(): void { this.sesion.salir(); this.pedidos.set([]); }
}
