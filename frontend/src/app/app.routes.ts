import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';

export const routes: Routes = [
  { path: '', redirectTo: 'welcome', pathMatch: 'full' },
  { path: 'welcome', loadComponent: () => import('./features/landing/pages/landing/landing').then(m => m.Landing), title: 'Segunda Chance | Encontre seu próximo item' },
  { path: '', loadComponent: () => import('./features/auth/auth-layout').then(m => m.AuthLayout), children: [
    { path: 'login', loadComponent: () => import('./features/auth/pages/login/login').then(m => m.Login), title: 'Entrar | Segunda Chance' },
    { path: 'register', loadComponent: () => import('./features/auth/pages/register/register').then(m => m.Register), title: 'Criar conta | Segunda Chance' },
  ] },
  { path: 'ads', loadComponent: () => import('./features/ads/pages/ads-list/ads-list').then(m => m.AdsList), title: 'Produtos | Segunda Chance' },
  { path: 'ads/:id', loadComponent: () => import('./features/ads/pages/ad-details/ad-details').then(m => m.AdDetails), title: 'Produto | Segunda Chance' },
  { path: 'pedidos', canActivate: [authGuard], loadComponent: () => import('./features/orders/pages/orders/orders').then(m => m.Orders), title: 'Meus pedidos | Segunda Chance' },
  { path: 'pedidos/:id', canActivate: [authGuard], loadComponent: () => import('./features/orders/pages/orders/orders').then(m => m.Orders), title: 'Detalhes do pedido | Segunda Chance' },
  { path: 'requests', redirectTo: 'requests/sent', pathMatch: 'full' },
  { path: 'requests/sent', canActivate: [authGuard], loadComponent: () => import('./features/requests/pages/requests-sent/requests-sent').then(m => m.RequestsSent), title: 'Meus interesses | Segunda Chance' },
  { path: 'profile', canActivate: [authGuard], loadComponent: () => import('./features/profile/pages/profile/profile').then(m => m.Profile), title: 'Meu perfil | Segunda Chance' },
  { path: 'profile/edit', canActivate: [authGuard], loadComponent: () => import('./features/profile/pages/profile-edit/profile-edit').then(m => m.ProfileEdit), title: 'Editar perfil | Segunda Chance' },
  { path: 'about', loadComponent: () => import('./features/about/pages/about/about').then(m => m.About), title: 'Sobre | Segunda Chance' },
  { path: '404', loadComponent: () => import('./pages/not-found/not-found').then(m => m.NotFound), title: 'Página não encontrada' },
  { path: '**', redirectTo: '404' },
];
