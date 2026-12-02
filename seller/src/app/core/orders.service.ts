import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { SellerAuth } from './auth.service';

export interface SellerOrder {
  id: number;
  anuncioTitulo: string;
  total: number;
  status: string;
}

@Injectable({ providedIn: 'root' })
export class SellerOrders {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(SellerAuth);

  list(): Promise<SellerOrder[]> {
    return firstValueFrom(this.http.get<SellerOrder[]>(`${environment.apiUrl}/api/pedidos/vendas`, {
      headers: this.auth.authorizationHeaders(),
    }));
  }
}
