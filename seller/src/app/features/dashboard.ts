import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SellerAuth } from '../core/auth.service';
import { SellerStore } from '../core/store';
import { money } from '../core/models';
@Component({selector:'sc-dashboard',imports:[RouterLink],templateUrl:'./dashboard.html'})
export class Dashboard {
  readonly store=inject(SellerStore);
  readonly demo=inject(SellerAuth).session()?.mode==='demo';
  readonly days=signal(30);
  readonly money=money;
  readonly salesPeriod=computed(()=>this.store.period(this.days()));
  readonly gross=computed(()=>this.store.periodGross(this.days()));
  readonly fees=computed(()=>this.store.periodFees(this.days()));
  readonly ticket=computed(()=>this.salesPeriod().length?Math.round(this.gross()/this.salesPeriod().length):0);
  readonly bars=computed(()=>{
    const days=this.days();const slots=days===7?7:days===30?10:12;
    const step=days/slots;
    const values=Array.from({length:slots},(_,i)=>{
      const from=Date.now()-(days-i*step)*86400000;
      const to=Date.now()-(days-(i+1)*step)*86400000;
      return this.store.paid().filter(o=>{const t=new Date(o.createdAt).getTime();return t>=from&&t<to;}).reduce((n,o)=>n+o.totalCents,0);
    });
    const max=Math.max(1,...values);
    return values.map((v,i)=>({label:days===7?['S','T','Q','Q','S','S','D'][i]:String(i+1).padStart(2,'0'),height:Math.max(v===0?4:12,(v/max)*94),value:v}));
  });
  readonly top=computed(()=>this.store.topProducts());
}
