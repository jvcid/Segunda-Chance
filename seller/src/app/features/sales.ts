import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SellerAuth } from '../core/auth.service';
import { catalogError } from '../core/catalog.service';
import { SaleStatus, money } from '../core/models';
import { SellerOrder, SellerOrders } from '../core/orders.service';
import { SellerStore } from '../core/store';

const statusLabels: ReadonlyMap<string, string> = new Map([
  ['PENDENTE_PAGAMENTO', 'Pendente'],
  ['PAGO', 'Pago'],
  ['RECUSADO', 'Recusado'],
  ['CANCELADO', 'Cancelado'],
]);

@Component({selector:'sc-sales',imports:[FormsModule],templateUrl:'./sales.html'})
export class Sales {
  private readonly auth = inject(SellerAuth);
  private readonly ordersService = inject(SellerOrders);
  private readonly currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
  readonly demo = this.auth.session()?.mode === 'demo';
  readonly orders = signal<SellerOrder[]>([]);
  readonly loading = signal(false);
  readonly loadError = signal('');

  readonly store=inject(SellerStore);
  readonly money=money;
  readonly status=signal('ALL');
  readonly showForm=signal(false);
  readonly error=signal('');
  readonly notice=signal('');
  productId='';buyerId='B-000001';quantity=1;
  readonly visible=()=>this.store.sales().filter(o=>this.status()==='ALL'||o.status===this.status());

  constructor() {
    if (!this.demo) void this.loadOrders();
  }

  async loadOrders(): Promise<void> {
    this.loading.set(true);
    this.loadError.set('');
    try {
      this.orders.set(await this.ordersService.list());
    } catch (error) {
      this.loadError.set(catalogError(error, 'Não foi possível carregar as vendas.'));
    } finally {
      this.loading.set(false);
    }
  }

  statusLabel(status: string): string {
    return statusLabels.get(status) ?? status;
  }

  formatTotal(total: number): string {
    return this.currency.format(total);
  }

  create(){this.error.set('');this.productId=this.store.products().find(p=>p.status==='PUBLISHED'&&p.stock>0)?.id||'';this.quantity=1;this.showForm.set(true);}
  save(){try{this.store.createSale(this.buyerId,this.productId,Number(this.quantity));this.showForm.set(false);this.error.set('');this.notice.set('Pedido de demonstração registrado. O estoque foi reservado.');}
    catch(e){this.error.set(e instanceof Error?e.message:'Não foi possível criar o pedido.');}}
  transition(id:string,to:SaleStatus){
    if(!confirm(to==='PAID'?'Confirmar pagamento SIMULADO deste pedido?':'Cancelar pedido e devolver unidades ao estoque?'))return;
    try{this.store.transition(id,to);this.notice.set(to==='PAID'?'Pagamento de demonstração confirmado.':'Pedido cancelado e estoque devolvido.');this.error.set('');}
    catch(e){this.error.set(e instanceof Error?e.message:'Erro ao atualizar o pedido.');}
  }
}
