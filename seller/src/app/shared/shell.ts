import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { SellerAuth } from '../core/auth.service';
@Component({selector:'sc-shell',imports:[RouterOutlet,RouterLink,RouterLinkActive],templateUrl:'./shell.html'})
export class Shell {
  readonly auth=inject(SellerAuth);
  private readonly router=inject(Router);
  readonly open=signal(false);
  readonly navigation=[
    {path:'/dashboard',text:'Visão geral',icon:'▦'},
    {path:'/products',text:'Produtos e estoque',icon:'▣'},
    {path:'/sales',text:'Vendas',icon:'▤'},
    {path:'/finance',text:'Financeiro',icon:'◈'},
    {path:'/settings',text:'Configurações',icon:'⚙'},
  ];
  close(){this.open.set(false);}
  logout(){this.auth.logout();this.router.navigate(['/login']);}
}
