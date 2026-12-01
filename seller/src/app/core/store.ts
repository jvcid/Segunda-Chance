import { Injectable, computed, inject, signal } from '@angular/core';
import { Product, ProductInput, Sale, SaleStatus, canTransition, feeFor, validateProduct } from './models';
import { SellerAuth } from './auth.service';
const KEY='sc_seller_store_v3';
const daysAgo=(days: number) => new Date(Date.now()-days*86400000).toISOString();
const sampleProducts: Product[] = [
  {id:'P-001',sku:'NOTE-002',title:'Notebook seminovo 14 polegadas',description:'Notebook revisado e em bom estado, ideal para trabalho e estudo.',kind:'PHYSICAL',category:'Computação',priceCents:185000,stock:8,status:'PUBLISHED',createdAt:daysAgo(55)},
  {id:'P-002',sku:'MON-108',title:'Monitor Full HD 24 polegadas',description:'Monitor usado em excelente estado, acompanha cabo e suporte.',kind:'PHYSICAL',category:'Eletrônicos',priceCents:64000,stock:4,status:'PUBLISHED',createdAt:daysAgo(49)},
  {id:'P-003',sku:'SW-PRO-01',title:'Licença de software demonstrativa',description:'Produto digital ilustrativo. Entrega de licença não implementada.',kind:'SOFTWARE',category:'Software',priceCents:9900,stock:15,status:'PUBLISHED',createdAt:daysAgo(37)},
  {id:'P-004',sku:'LIV-012',title:'Coleção de livros de algoritmos',description:'Livros técnicos em bom estado para estudos de computação.',kind:'PHYSICAL',category:'Livros',priceCents:18000,stock:3,status:'PUBLISHED',createdAt:daysAgo(31)},
  {id:'P-005',sku:'MOU-033',title:'Mouse sem fio ergonômico',description:'Mouse confortável e funcional, com bateria recarregável.',kind:'PHYSICAL',category:'Eletrônicos',priceCents:7800,stock:0,status:'PAUSED',createdAt:daysAgo(24)},
];
const demoSale=(id:string,buyerId:string,productId:string,productName:string,unitPriceCents:number,quantity:number,status:SaleStatus,days:number): Sale => ({id,buyerId,productId,productName,unitPriceCents,quantity,totalCents:unitPriceCents*quantity,feeCents:feeFor(unitPriceCents*quantity),status,createdAt:daysAgo(days)});
const sampleSales:Sale[]=[
  demoSale('V-1001','B-000231','P-001','Notebook seminovo 14 polegadas',185000,1,'PAID',2),
  demoSale('V-1002','B-000418','P-002','Monitor Full HD 24 polegadas',64000,2,'PAID',4),
  demoSale('V-1003','B-000214','P-003','Licença de software demonstrativa',9900,3,'PAID',8),
  demoSale('V-1004','B-000127','P-004','Coleção de livros de algoritmos',18000,1,'PAID',13),
  demoSale('V-1005','B-000541','P-002','Monitor Full HD 24 polegadas',64000,1,'PENDING',1),
  demoSale('V-1006','B-000333','P-001','Notebook seminovo 14 polegadas',185000,1,'CANCELLED',20),
  demoSale('V-1007','B-000451','P-003','Licença de software demonstrativa',9900,2,'PAID',43),
];
@Injectable({providedIn:'root'})
export class SellerStore {
  private readonly auth=inject(SellerAuth);
  readonly products=signal<Product[]>([]);
  readonly sales=signal<Sale[]>([]);
  readonly paid=computed(()=>this.sales().filter(o=>o.status==='PAID'));
  readonly gross=computed(()=>this.paid().reduce((acc,o)=>acc+o.totalCents,0));
  readonly fees=computed(()=>this.paid().reduce((acc,o)=>acc+o.feeCents,0));
  readonly net=computed(()=>this.gross()-this.fees());
  readonly ticket=computed(()=>this.paid().length?Math.round(this.gross()/this.paid().length):0);
  readonly lowStock=computed(()=>this.products().filter(p=>p.stock<=3));
  readonly pending=computed(()=>this.sales().filter(o=>o.status==='PENDING').length);
  constructor(){ this.reload(); }
  private storageKey(){ return `${KEY}:${this.auth.session()?.sellerId || 'anonymous'}`; }
  reload(){
    const s=this.auth.session();
    if(!s){this.products.set([]);this.sales.set([]);return;}
    let parsed:{products:Product[],sales:Sale[]}|null=null;
    try {const value=localStorage.getItem(this.storageKey());if(value)parsed=JSON.parse(value)}catch{parsed=null}
    if(parsed && Array.isArray(parsed.products) && Array.isArray(parsed.sales)) {this.products.set(parsed.products);this.sales.set(parsed.sales);return;}
    this.products.set(s.mode==='demo'?sampleProducts.map(x=>({...x})):[]);
    this.sales.set(s.mode==='demo'?sampleSales.map(x=>({...x})):[]);
    this.save();
  }
  reset(){localStorage.removeItem(this.storageKey());this.reload();}
  private save(){localStorage.setItem(this.storageKey(),JSON.stringify({products:this.products(),sales:this.sales()}));}
  saveProduct(input:ProductInput,id?:string){
    validateProduct(input);
    if(this.products().some(p=>p.sku.toLowerCase()===input.sku.trim().toLowerCase()&&p.id!==id))throw new Error('Este SKU já está cadastrado.');
    if(id){if(!this.products().some(p=>p.id===id))throw new Error('Produto não encontrado.');this.products.update(v=>v.map(p=>p.id===id?{...p,...input}:p));}
    else {const next=crypto.randomUUID();this.products.update(v=>[{...input,id:next,createdAt:new Date().toISOString()},...v]);}
    this.save();
  }
  removeProduct(id:string){
    if(this.sales().some(o=>o.productId===id))throw new Error('Produto com histórico de vendas não pode ser excluído. Pause-o.');
    this.products.update(p=>p.filter(x=>x.id!==id));this.save();
  }
  createSale(buyerId:string,productId:string,quantity:number){
    const product=this.products().find(p=>p.id===productId);
    if(!product)throw new Error('Produto não encontrado.');
    if(!/^B-[0-9]{6,}$/.test(buyerId.trim()))throw new Error('Informe um Buyer ID no formato B-000001.');
    if(!Number.isSafeInteger(quantity)||quantity<=0)throw new Error('Quantidade inválida.');
    if(product.status!=='PUBLISHED')throw new Error('Produto não está publicado.');
    if(product.stock<quantity)throw new Error('Estoque insuficiente para esta venda.');
    const totalCents=product.priceCents*quantity;
    if(!Number.isSafeInteger(totalCents)||totalCents<=0)throw new Error('Valor da venda inválido.');
    const sale:Sale={id:'V-'+crypto.randomUUID().slice(0,8).toUpperCase(),buyerId:buyerId.trim(),productId,productName:product.title,unitPriceCents:product.priceCents,quantity,totalCents,feeCents:feeFor(totalCents),status:'PENDING',createdAt:new Date().toISOString()};
    this.products.update(v=>v.map(p=>p.id===productId?{...p,stock:p.stock-quantity}:p));
    this.sales.update(v=>[sale,...v]);this.save();
  }
  transition(id:string,status:SaleStatus){
    const sale=this.sales().find(o=>o.id===id);
    if(!sale)throw new Error('Venda não encontrada.');
    if(!canTransition(sale.status,status))throw new Error('Transição de status não permitida.');
    if(status==='CANCELLED')this.products.update(v=>v.map(p=>p.id===sale.productId?{...p,stock:p.stock+sale.quantity}:p));
    this.sales.update(v=>v.map(o=>o.id===id?{...o,status}:o));this.save();
  }
  period(days:number){const cutoff=Date.now()-days*86400000;return this.paid().filter(s=>new Date(s.createdAt).getTime()>=cutoff);}
  periodGross(days:number){return this.period(days).reduce((n,s)=>n+s.totalCents,0);}
  periodFees(days:number){return this.period(days).reduce((n,s)=>n+s.feeCents,0);}
  topProducts(){const sums=new Map<string,{title:string,units:number,gross:number}>();for(const sale of this.paid()){const v=sums.get(sale.productId)||{title:sale.productName,units:0,gross:0};v.units+=sale.quantity;v.gross+=sale.totalCents;sums.set(sale.productId,v)}return [...sums.values()].sort((a,b)=>b.gross-a.gross).slice(0,5);}
}
