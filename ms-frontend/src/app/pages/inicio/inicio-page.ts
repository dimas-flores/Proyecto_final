import { Component, OnInit, inject, signal } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { NEGOCIO } from '../../negocio';
import { ApiService } from '../../services/api.service';
import { IdiomaService } from '../../services/idioma.service';

interface Servicio { id: number; titulo: string; descripcion: string; }
interface Historia extends Servicio { imagen: string; }
@Component({ selector: 'app-inicio-page', imports: [RouterLink], templateUrl: './inicio-page.html' })
export class InicioPage implements OnInit {
  readonly negocio = NEGOCIO;
  private readonly api = inject(ApiService);
  readonly i = inject(IdiomaService);
  readonly servicios = signal<Servicio[]>([]);
  readonly historias = signal<Historia[]>([]);
  readonly mapaIncrustado = inject(DomSanitizer).bypassSecurityTrustResourceUrl(
    'https://maps.google.com/maps?q=' + encodeURIComponent(NEGOCIO.direcciones[0] + ', Puno, Perú') + '&output=embed');
  ngOnInit(): void {
    this.api.get<Servicio[]>('servicio').subscribe(d => this.servicios.set(d));
    this.api.get<Historia[]>('historia').subscribe(d => this.historias.set(d));
  }
  readonly fotos = [
    ['clinica-cirugia.jpg', 'Cirugía', 'Quirófano equipado para esterilizaciones, fracturas y tejidos blandos.'],
    ['clinica-monitoreo.webp', 'Monitoreo', 'Anestesia controlada y monitoreo durante toda la cirugía.'],
    ['clinica-ecografia.jpg', 'Ecografía', 'Ecografías en la clínica para un diagnóstico rápido.'],
    ['clinica-hospitalizacion.webp', 'Hospitalización', 'Pacientes internados con suero por bomba de infusión.'],
    ['clinica-rayosx.jpg', 'Rayos X', 'Equipo de rayos X digital en la clínica.'],
  ];
}
