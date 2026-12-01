import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { SellerAuth } from '../core/auth.service';
import { SellerStore } from '../core/store';

@Component({selector:'sc-login',imports:[FormsModule],templateUrl:'./login.html'})
export class Login {
  readonly auth=inject(SellerAuth);
  private readonly router=inject(Router);
  private readonly store=inject(SellerStore);
  email='';password='';storeName='';
  readonly error=signal('');readonly busy=signal(false);
  demo(){this.auth.startDemo();this.store.reload();this.router.navigate(['/dashboard']);}
  async login(){
    if(!this.email||!this.password){this.error.set('Preencha o e-mail e a senha.');return;}
    this.busy.set(true);this.error.set('');
    try {await this.auth.login(this.email,this.password);if(this.auth.session()){this.store.reload();this.router.navigate(['/dashboard']);}}
    catch {this.error.set('Não foi possível autenticar. Confira as credenciais e se a API está ativa.');}
    finally{this.busy.set(false);}
  }
  async activate(){
    if(this.storeName.trim().length<3){this.error.set('Informe um nome de loja com pelo menos três caracteres.');return;}
    this.busy.set(true);this.error.set('');
    try{await this.auth.createSeller(this.storeName);this.store.reload();this.router.navigate(['/dashboard']);}
    catch{this.error.set('Não foi possível ativar o perfil. Confira a API e tente novamente.');}
    finally{this.busy.set(false);}
  }
}
