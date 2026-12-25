import { DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { CarritoService } from '../../services/carrito.service';
import { IdiomaService } from '../../services/idioma.service';
import { NotificacionService } from '../../services/notificacion.service';
import { SesionService } from '../../services/sesion.service';

@Component({ selector: 'app-carrito-page', imports: [DecimalPipe, FormsModule, RouterLink], templateUrl: './carrito-page.html' })
export class CarritoPage {
  private readonly api = inject(ApiService);
  private readonly aviso = inject(NotificacionService);
  private readonly router = inject(Router);
  readonly carrito = inject(CarritoService);
  readonly sesion = inject(SesionService);
  readonly i = inject(IdiomaService);
  documento = ''; telefono = '';

  pedir(): void {
    if (!/^(\d{8}|\d{11})$/.test(this.documento) || !this.telefono.trim()) {
      this.aviso.error(this.i.t('Ingrese DNI (8) o RUC (11) y teléfono', 'Enter your ID (8 or 11 digits) and phone'));
      return;
    }
    const items = this.carrito.lineas().map(l => ({ productoId: l.id, cantidad: l.cantidad }));
    this.api.post('pedido', { documento: this.documento, telefono: this.telefono, items }).subscribe(() => {
      this.carrito.vaciar();
      this.aviso.exito(this.i.t('Pedido registrado. Se paga al recoger o por Yape.', 'Order placed. Pay at pickup or by Yape.'));
      this.router.navigateByUrl('/cuenta');
    });
  }
}
