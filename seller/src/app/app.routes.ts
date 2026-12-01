import { Routes } from '@angular/router';
import { sellerGuard } from './core/auth.service';
export const routes: Routes = [
  {path:'login',loadComponent:()=>import('./features/login').then(m=>m.Login)},
  {path:'',canActivate:[sellerGuard],loadComponent:()=>import('./shared/shell').then(m=>m.Shell),children:[
    {path:'',pathMatch:'full',redirectTo:'dashboard'},
    {path:'dashboard',loadComponent:()=>import('./features/dashboard').then(m=>m.Dashboard)},
    {path:'products',loadComponent:()=>import('./features/products').then(m=>m.Products)},
    {path:'sales',loadComponent:()=>import('./features/sales').then(m=>m.Sales)},
    {path:'finance',loadComponent:()=>import('./features/finance').then(m=>m.Finance)},
    {path:'settings',loadComponent:()=>import('./features/settings').then(m=>m.Settings)},
  ]},
  {path:'**',redirectTo:''},
];
