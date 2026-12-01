export type ProductKind = 'PHYSICAL' | 'SOFTWARE';
export type ProductStatus = 'DRAFT' | 'PUBLISHED' | 'PAUSED';
export type SaleStatus = 'PENDING' | 'PAID' | 'CANCELLED';

export interface Product {
  id: string;
  sku: string;
  title: string;
  description: string;
  kind: ProductKind;
  category: string;
  priceCents: number;
  stock: number;
  status: ProductStatus;
  createdAt: string;
}
export interface Sale {
  id: string;
  buyerId: string;
  productId: string;
  productName: string;
  unitPriceCents: number;
  quantity: number;
  totalCents: number;
  feeCents: number;
  status: SaleStatus;
  createdAt: string;
}
export interface ProductInput {
  sku: string;
  title: string;
  description: string;
  kind: ProductKind;
  category: string;
  priceCents: number;
  stock: number;
  status: ProductStatus;
}
export const DEMO_FEE_BPS = 500;
export function money(cents: number): string {
  return (cents / 100).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}
export function feeFor(totalCents: number): number {
  return Math.round(totalCents * DEMO_FEE_BPS / 10000);
}
export function centsFromPrice(price: number, maxPrice = 1000000): number {
  if (!Number.isFinite(price) || price < 0.01 || price > maxPrice) throw new Error('Informe um preço válido, maior que zero.');
  if(Math.abs(price-Math.round(price*100)/100)>0.00000001) throw new Error('Use no máximo duas casas decimais.');
  return Math.round(price * 100);
}
export function validateProduct(p: ProductInput): void {
  if (p.title.trim().length < 3 || p.title.trim().length > 100) throw new Error('O título deve ter de 3 a 100 caracteres.');
  if (p.description.trim().length < 10 || p.description.trim().length > 1500) throw new Error('A descrição deve ter de 10 a 1500 caracteres.');
  if (p.sku.trim().length < 3 || p.sku.trim().length > 40) throw new Error('O SKU deve ter de 3 a 40 caracteres.');
  if (!p.category.trim()) throw new Error('Selecione uma categoria.');
  if (!Number.isSafeInteger(p.stock) || p.stock < 0) throw new Error('Estoque precisa ser inteiro e não negativo.');
  if (!Number.isSafeInteger(p.priceCents) || p.priceCents <= 0) throw new Error('Preço inválido.');
  if (!['PHYSICAL','SOFTWARE'].includes(p.kind)) throw new Error('Tipo inválido.');
  if (!['DRAFT','PUBLISHED','PAUSED'].includes(p.status)) throw new Error('Status inválido.');
  if (p.status === 'PUBLISHED' && p.stock === 0) throw new Error('Para publicar, informe um estoque disponível.');
}
export function canTransition(from: SaleStatus, to: SaleStatus): boolean {
  return from === 'PENDING' && (to === 'PAID' || to === 'CANCELLED');
}
