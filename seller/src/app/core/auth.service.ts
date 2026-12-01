import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';

export interface SellerSession { userId: number | null; buyerId: string | null; sellerId: string; storeName: string; mode: 'demo' | 'api'; }
interface LoginResponse { token: string }
interface IdentityResponse { userId: number; buyerId: string; sellerId: string | null; storeName: string | null; }
const KEY='sc_seller_session_v2';
const TOKEN='sc_seller_demo_jwt';
const API=environment.apiUrl;
@Injectable({providedIn:'root'})
export class SellerAuth {
  readonly session = signal<SellerSession | null>(this.load());
  readonly onboarding = signal(false);
  private token = '';
  private readonly http = inject(HttpClient);
  authorizationHeaders() { return { Authorization: `Bearer ${this.token}` }; }
  private load(): SellerSession | null {
    try { const raw = sessionStorage.getItem(KEY); if(!raw)return null;const parsed=JSON.parse(raw) as SellerSession;return parsed.mode==='demo'?parsed:null; } catch { return null; }
  }
  startDemo(): void { this.set({userId:null,buyerId:'DEMO-B-000001',sellerId:'DEMO-S-000001',storeName:'Loja Exemplo',mode:'demo'}); }
  async login(email: string, password: string): Promise<void> {
    const response = await firstValueFrom(this.http.post<LoginResponse>(`${API}/api/auth/login`,{email,password}));
    this.token=response.token;
    const identity = await firstValueFrom(this.http.get<IdentityResponse>(`${API}/api/account/me`,{headers:this.authorizationHeaders()}));
    if (!identity.sellerId) { this.onboarding.set(true); return; }
    this.set({userId:identity.userId,buyerId:identity.buyerId,sellerId:identity.sellerId,storeName:identity.storeName || 'Minha loja',mode:'api'});
  }
  async createSeller(storeName: string): Promise<void> {
    if (!this.token) throw new Error('Faça login novamente.');
    const identity = await firstValueFrom(this.http.post<IdentityResponse>(`${API}/api/account/seller`, {storeName}, {headers:this.authorizationHeaders()}));
    if (!identity.sellerId) throw new Error('Não foi possível ativar a loja.');
    this.onboarding.set(false);
    this.set({userId:identity.userId,buyerId:identity.buyerId,sellerId:identity.sellerId,storeName:identity.storeName||storeName,mode:'api'});
  }
  private set(value: SellerSession) { sessionStorage.setItem(KEY,JSON.stringify(value)); this.session.set(value); }
  logout() { this.token=''; sessionStorage.removeItem(KEY); sessionStorage.removeItem(TOKEN); this.onboarding.set(false); this.session.set(null); }
}
export const sellerGuard: CanActivateFn = () => inject(SellerAuth).session() ? true : inject(Router).createUrlTree(['/login']);
