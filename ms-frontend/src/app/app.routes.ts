import { Routes } from '@angular/router';
import { CajaPage } from './pages/caja/caja-page';
import { InventarioPage } from './pages/inventario/inventario-page';
import { PersonaPage } from './pages/persona/persona-page';
import { TransaccionPage } from './pages/transaccion/transaccion-page';
import { CuentaPage } from './pages/cuenta/cuenta-page';
import { DetallePage } from './pages/detalle/detalle-page';
import { PedidosPage } from './pages/pedidos/pedidos-page';
import { soloAdmin } from './services/sesion.service';
import { CarritoPage } from './pages/carrito/carrito-page';
import { CategoriaPage } from './pages/categoria/categoria-page';
import { InicioPage } from './pages/inicio/inicio-page';
import { ProductoPage } from './pages/producto/producto-page';
import { TiendaPage } from './pages/tienda/tienda-page';

export const routes: Routes = [
  { path: '', component: InicioPage },
  { path: 'tienda', component: TiendaPage },
  { path: 'tienda/:id', component: DetallePage },
  { path: 'cuenta', component: CuentaPage },
  { path: 'pedidos', canActivate: [soloAdmin], component: PedidosPage },
  { path: 'carrito', component: CarritoPage },
  { path: 'categorias', canActivate: [soloAdmin], component: CategoriaPage },
  { path: 'productos', canActivate: [soloAdmin], component: ProductoPage },
  { path: 'clientes', canActivate: [soloAdmin], component: PersonaPage, data: { ruta: 'cliente' } },
  { path: 'proveedores', canActivate: [soloAdmin], component: PersonaPage, data: { ruta: 'proveedor' } },
  { path: 'compras', canActivate: [soloAdmin], component: TransaccionPage, data: { ruta: 'compra' } },
  { path: 'ventas', canActivate: [soloAdmin], component: TransaccionPage, data: { ruta: 'venta' } },
  { path: 'inventario', canActivate: [soloAdmin], component: InventarioPage },
  { path: 'caja', canActivate: [soloAdmin], component: CajaPage },
  { path: '**', redirectTo: '' }
];
