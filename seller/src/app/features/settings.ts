import { Component, inject, signal } from '@angular/core';
import { SellerAuth } from '../core/auth.service';
import { SellerStore } from '../core/store';
@Component({selector:'sc-settings',templateUrl:'./settings.html'})
export class Settings {
  readonly auth=inject(SellerAuth);
  readonly store=inject(SellerStore);
  readonly message=signal('');
  reset(){if(confirm('Restaurar dados de demonstração? Suas alterações locais serão perdidas.')){this.store.reset();this.message.set('Dados locais restaurados.');}}
}
