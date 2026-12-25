import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Persona } from '../../models/comercio';
import { ApiService } from '../../services/api.service';
import { NotificacionService } from '../../services/notificacion.service';
import { exportarPdf } from '../../services/pdf';

/** Sirve para clientes y para proveedores: la ruta indica cuál. */
@Component({ selector: 'app-persona-page', imports: [ReactiveFormsModule], templateUrl: './persona-page.html' })
export class PersonaPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly aviso = inject(NotificacionService);
  readonly ruta: string = inject(ActivatedRoute).snapshot.data['ruta'];
  readonly titulo = this.ruta === 'cliente' ? 'Clientes' : 'Proveedores';
  readonly lista = signal<Persona[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly form = inject(FormBuilder).nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    documento: ['', [Validators.required, Validators.pattern(/^(\d{8}|\d{11})$/)]],
    telefono: [''],
  });

  ngOnInit(): void { this.listar(); }
  listar(): void { this.api.get<Persona[]>(this.ruta).subscribe(data => this.lista.set(data)); }
  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const id = this.editandoId();
    const datos = this.form.getRawValue();
    const peticion = id ? this.api.put(`${this.ruta}/${id}`, datos) : this.api.post(this.ruta, datos);
    peticion.subscribe(() => { this.aviso.exito('Guardado'); this.cancelar(); this.listar(); });
  }
  editar(p: Persona): void {
    this.editandoId.set(p.id!);
    this.form.setValue({ nombre: p.nombre, documento: p.documento, telefono: p.telefono ?? '' });
  }
  eliminar(p: Persona): void {
    if (confirm(`¿Eliminar "${p.nombre}"?`)) this.api.delete(`${this.ruta}/${p.id}`).subscribe(() => this.listar());
  }
  cancelar(): void { this.editandoId.set(null); this.form.reset(); }
  pdf(): void {
    exportarPdf(`Reporte de ${this.titulo}`, ['ID', 'Nombre', 'Documento', 'Teléfono'],
      this.lista().map(p => [p.id!, p.nombre, p.documento, p.telefono ?? '']));
  }
}
