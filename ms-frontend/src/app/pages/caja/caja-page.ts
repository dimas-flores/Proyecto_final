import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Caja } from '../../models/comercio';
import { ApiService } from '../../services/api.service';
import { NotificacionService } from '../../services/notificacion.service';
import { exportarPdf } from '../../services/pdf';

@Component({ selector: 'app-caja-page', imports: [FormsModule, DatePipe, DecimalPipe], templateUrl: './caja-page.html' })
export class CajaPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly aviso = inject(NotificacionService);
  readonly caja = signal<Caja>({ saldo: 0, movimientos: [] });
  tipo = 'INGRESO';
  monto = 0;
  concepto = 'Aporte de capital';

  ngOnInit(): void { this.listar(); }
  listar(): void { this.api.get<Caja>('caja').subscribe(data => this.caja.set(data)); }
  registrar(): void {
    if (!(this.monto > 0)) { this.aviso.error('El monto debe ser mayor a 0'); return; }
    this.api.post('caja/movimientos', { referencia: `MANUAL-${crypto.randomUUID()}`, tipo: this.tipo, monto: this.monto, concepto: this.concepto })
      .subscribe(() => { this.aviso.exito('Movimiento registrado'); this.monto = 0; this.listar(); });
  }
  pdf(): void {
    exportarPdf('Reporte de Caja', ['Fecha', 'Tipo', 'Concepto', 'Monto', 'Estado'],
      this.caja().movimientos.map(m => [new Date(m.fecha).toLocaleString('es-PE'), m.tipo, m.concepto ?? '', m.monto.toFixed(2), m.anulado ? 'ANULADO' : 'OK']),
      `Saldo actual: S/ ${this.caja().saldo.toFixed(2)}`);
  }
}
