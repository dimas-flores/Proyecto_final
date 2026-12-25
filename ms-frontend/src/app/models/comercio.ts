export interface Persona { id?: number; nombre: string; documento: string; telefono?: string; }
export interface Stock { productoId: number; cantidad: number; }
export interface MovimientoCaja { referencia: string; tipo: string; monto: number; concepto?: string; anulado: boolean; fecha: string; }
export interface Caja { saldo: number; movimientos: MovimientoCaja[]; }
export interface Detalle { productoId: number; producto: string; cantidad: number; precio: number; }
export interface Transaccion { id: number; proveedor?: string; cliente?: string; fecha: string; total: number; estado: string; detalles: Detalle[]; }
