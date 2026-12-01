import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { SellerAuth } from './auth.service';

export interface Category {
  id: number;
  name: string;
}

export interface ListingInput {
  titulo: string;
  descricao: string;
  preco: number;
  categoryId: number;
  tipo: 'VENDA';
}

export interface Listing extends Omit<ListingInput, 'tipo' | 'preco'> {
  id: number;
  categoryName: string;
  tipo: 'VENDA' | 'DOACAO';
  preco: number | null;
  status: 'DISPONIVEL' | 'RESERVADO' | 'FINALIZADO';
}

@Injectable({ providedIn: 'root' })
export class SellerCatalog {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(SellerAuth);
  private readonly listingsUrl = `${environment.apiUrl}/api/anuncios`;

  list(): Promise<Listing[]> {
    return firstValueFrom(this.http.get<Listing[]>(`${this.listingsUrl}/me`, {
      headers: this.auth.authorizationHeaders(),
    }));
  }

  categories(): Promise<Category[]> {
    return firstValueFrom(this.http.get<Category[]>(`${environment.apiUrl}/api/categories`));
  }

  save(input: ListingInput, id: number | null): Promise<Listing> {
    const options = { headers: this.auth.authorizationHeaders() };
    return firstValueFrom(id === null
      ? this.http.post<Listing>(this.listingsUrl, input, options)
      : this.http.put<Listing>(`${this.listingsUrl}/${id}`, input, options));
  }
}

export function catalogError(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'Não foi possível conectar à API. Tente novamente.';
    if (error.status === 401) return 'Sua sessão expirou. Entre novamente no Seller.';
    const message: unknown = error.error?.message;
    if (error.status >= 400 && error.status < 500 && typeof message === 'string' && message.trim()) {
      return message;
    }
  }
  return fallback;
}
