import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SellerStore } from '../core/store';
import { Product, ProductInput, centsFromPrice, money } from '../core/models';

const emptyDraft=():ProductInput=>({sku:'',title:'',description:'',kind:'PHYSICAL',category:'Eletrônicos',priceCents:0,stock:1,status:'DRAFT'});
@Component({selector:'sc-products',imports:[FormsModule],templateUrl:'./products.html'})
export class Products {
  readonly store=inject(SellerStore);
  readonly money=money;
  readonly search=signal('');
  readonly filter=signal('ALL');
  readonly editing=signal<string|null>(null);
  readonly showForm=signal(false);
  readonly error=signal('');
  readonly notice=signal('');
  draft:ProductInput=emptyDraft();
  price=0;
  readonly filtered=()=>this.store.products().filter(p=>(this.filter()==='ALL'||p.status===this.filter()) && (p.title+' '+p.sku).toLowerCase().includes(this.search().toLowerCase()));
  add(){this.editing.set(null);this.draft=emptyDraft();this.price=0;this.error.set('');this.showForm.set(true);}
  edit(p:Product){this.editing.set(p.id);this.draft={sku:p.sku,title:p.title,description:p.description,kind:p.kind,category:p.category,priceCents:p.priceCents,stock:p.stock,status:p.status};this.price=p.priceCents/100;this.error.set('');this.showForm.set(true);}
  save(){
    this.error.set('');this.notice.set('');
    try{this.draft.priceCents=centsFromPrice(Number(this.price));this.store.saveProduct(this.draft,this.editing()||undefined);this.showForm.set(false);this.notice.set('Produto salvo com sucesso.');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível salvar o produto.');}
  }
  remove(p:Product){
    if(!confirm(`Excluir o produto "${p.title}"?`))return;
    try{this.store.removeProduct(p.id);this.notice.set('Produto excluído.');this.error.set('');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível excluir.');}
  }
  toggle(p:Product){
    try{this.store.saveProduct({sku:p.sku,title:p.title,description:p.description,kind:p.kind,category:p.category,priceCents:p.priceCents,stock:p.stock,status:p.status==='PUBLISHED'?'PAUSED':'PUBLISHED'},p.id);this.notice.set('Status atualizado.');this.error.set('');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível atualizar.');}
  }
}
