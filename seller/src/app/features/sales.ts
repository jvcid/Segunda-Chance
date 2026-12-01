import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SaleStatus, money } from '../core/models';
import { SellerStore } from '../core/store';
@Component({selector:'sc-sales',imports:[FormsModule],templateUrl:'./sales.html'})
export class Sales {
  readonly store=inject(SellerStore);
  readonly money=money;
  readonly status=signal('ALL');
  readonly showForm=signal(false);
  readonly error=signal('');
  readonly notice=signal('');
  productId='';buyerId='B-000001';quantity=1;
  readonly visible=()=>this.store.sales().filter(o=>this.status()==='ALL'||o.status===this.status());
  create(){this.error.set('');this.productId=this.store.products().find(p=>p.status==='PUBLISHED'&&p.stock>0)?.id||'';this.quantity=1;this.showForm.set(true);}
  save(){try{this.store.createSale(this.buyerId,this.productId,Number(this.quantity));this.showForm.set(false);this.error.set('');this.notice.set('Pedido de demonstração registrado. O estoque foi reservado.');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível criar o pedido.');}}
  transition(id:string,to:SaleStatus){
    if(!confirm(to==='PAID'?'Confirmar pagamento SIMULADO deste pedido?':'Cancelar pedido e devolver unidades ao estoque?'))return;
    try{this.store.transition(id,to);this.notice.set(to==='PAID'?'Pagamento de demonstração confirmado.':'Pedido cancelado e estoque devolvido.');this.error.set('');}
    catch(e){this.error.set(e instanceof Error?e.message:'Erro ao atualizar o pedido.');}
  }
}
