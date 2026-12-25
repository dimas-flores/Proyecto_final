import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Producto } from '../models/producto';
import { NEGOCIO } from '../negocio';
import { ApiService } from '../services/api.service';
import { IdiomaService } from '../services/idioma.service';

/** Asistente por reglas: responde con los datos del negocio y el catálogo (no usa inteligencia artificial). */
@Component({
  selector: 'app-chat', imports: [FormsModule],
  template: `
    @if (abierto()) {
      <div class="chat" role="dialog" aria-label="Asistente">
        <header>{{ i.t('Asistente BALTO', 'BALTO assistant') }} <button class="secundario" (click)="abierto.set(false)">×</button></header>
        <div class="mensajes">@for (m of mensajes(); track $index) { <p [class.mio]="m.mio">{{ m.texto }}</p> }</div>
        <form (ngSubmit)="enviar()"><input name="t" [(ngModel)]="texto" [placeholder]="i.t('Pregunta por horarios o productos', 'Ask about hours or products')"><button type="submit">➤</button></form>
      </div>
    } @else {
      <button class="chat-boton" (click)="abrir()">💬 {{ i.t('¿Te ayudo?', 'Need help?') }}</button>
    }`,
})
export class Chat {
  private readonly api = inject(ApiService);
  readonly i = inject(IdiomaService);
  readonly abierto = signal(false);
  readonly mensajes = signal<{ texto: string; mio: boolean }[]>([]);
  private productos: Producto[] = [];
  texto = '';

  abrir(): void {
    this.abierto.set(true);
    if (!this.mensajes().length) this.decir(this.i.t('Hola 🐾 Pregúntame por horarios, dirección, citas, pagos o un producto.', 'Hi 🐾 Ask me about hours, address, appointments, payments or a product.'));
    this.api.get<Producto[]>('producto').subscribe(p => (this.productos = p));
  }
  enviar(): void {
    const pregunta = this.texto.trim();
    if (!pregunta) return;
    this.mensajes.update(m => [...m, { texto: pregunta, mio: true }]);
    this.texto = '';
    this.decir(this.responder(pregunta.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '')));
  }
  private decir(texto: string): void { this.mensajes.update(m => [...m, { texto, mio: false }]); }
  private responder(q: string): string {
    if (/horario|hora|abren|open|hours/.test(q)) return `${NEGOCIO.horario}. Hospitalización: 24 horas.`;
    if (/direccion|donde|ubica|address|where/.test(q)) return NEGOCIO.direcciones.join(' · ');
    if (/cita|whatsapp|telefono|urgencia|appointment|phone/.test(q)) return `WhatsApp / llamadas: ${NEGOCIO.telefono}`;
    if (/pago|yape|tarjeta|pay/.test(q)) return 'Pedidos web: pagas al recoger o coordinas por Yape. En el local: tarjeta, Yape, transferencia y efectivo.';
    const palabras = q.split(/\W+/).filter(p => p.length > 2);
    const hallados = this.productos.filter(p => palabras.some(w => p.nombre.toLowerCase().includes(w))).slice(0, 4);
    if (hallados.length) return hallados.map(p => `${p.nombre}: S/ ${p.precio.toFixed(2)}`).join('\n');
    return this.i.t('No tengo esa respuesta. Escríbenos por WhatsApp al ', 'I do not know that one. WhatsApp us at ') + NEGOCIO.telefono + '.';
  }
}
