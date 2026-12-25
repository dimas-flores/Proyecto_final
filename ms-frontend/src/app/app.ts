import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { CarritoService } from './services/carrito.service';
import { Chat } from './componentes/chat';
import { IdiomaService } from './services/idioma.service';
import { SesionService } from './services/sesion.service';
import { LoadingService } from './services/loading.service';
import { NotificacionService } from './services/notificacion.service';

@Component({
  imports: [Chat, RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App { protected readonly sesion = inject(SesionService); protected readonly i = inject(IdiomaService); protected readonly carrito = inject(CarritoService); protected readonly loading = inject(LoadingService); protected readonly notificacion = inject(NotificacionService); }
