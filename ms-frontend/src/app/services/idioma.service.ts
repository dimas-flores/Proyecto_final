import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class IdiomaService {
  readonly ingles = signal(false);
  t(es: string, en: string): string { return this.ingles() ? en : es; }
  cambiar(): void { this.ingles.update(v => !v); }
}
