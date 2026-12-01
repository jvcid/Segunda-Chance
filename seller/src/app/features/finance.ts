import { Component, computed, inject, signal } from '@angular/core';
import { SellerStore } from '../core/store';
import { money } from '../core/models';
@Component({selector:'sc-finance',templateUrl:'./finance.html'})
export class Finance {
  readonly store=inject(SellerStore);readonly money=money;readonly days=signal(90);
  readonly paid=computed(()=>this.store.period(this.days()));
  readonly gross=computed(()=>this.store.periodGross(this.days()));
  readonly fees=computed(()=>this.store.periodFees(this.days()));
  readonly net=computed(()=>this.gross()-this.fees());
  readonly ticket=computed(()=>this.paid().length?Math.round(this.gross()/this.paid().length):0);
}
