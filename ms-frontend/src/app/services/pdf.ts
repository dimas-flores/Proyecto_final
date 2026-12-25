import { jsPDF } from 'jspdf';
import autoTable from 'jspdf-autotable';

export function exportarPdf(titulo: string, cabecera: string[], filas: (string | number)[][], pie?: string): void {
  const doc = new jsPDF();
  doc.setFontSize(16);
  doc.text(titulo, 14, 16);
  doc.setFontSize(10);
  doc.text(`Generado: ${new Date().toLocaleString('es-PE')}`, 14, 23);
  autoTable(doc, { head: [cabecera], body: filas, startY: 28, foot: pie ? [[{ content: pie, colSpan: cabecera.length }]] : undefined });
  doc.save(`${titulo.toLowerCase().replaceAll(' ', '-')}.pdf`);
}
