import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../../environments/environment';
import { RouterLink } from '@angular/router';

import { UsersService } from '../../services/users';
import { User } from '../../models/user';

import { Header } from '../../../../shared/components/layout/header/header';

@Component({
  selector: 'app-profile',
  imports: [Header, RouterLink],
  templateUrl: './profile.html',
  styleUrl: './profile.scss',
})
export class Profile {
  private readonly usersService = inject(UsersService);
  private readonly http = inject(HttpClient);
  readonly buyerCode = signal<string>('');
  readonly sellerCode = signal<string | null>(null);
  readonly sellerUrl = environment.sellerUrl;

  readonly user = signal<User | null>(null);

  readonly isLoading = signal(true);
  readonly hasError = signal(false);

  constructor() {
    this.loadUser();
  }

  loadUser(): void {
    this.isLoading.set(true);
    this.hasError.set(false);

    this.usersService.getMe().subscribe({
      next: (user) => {
        this.user.set(user);
        this.http.get<{buyerId:string;sellerId:string|null}>(`${environment.apiUrl}/api/account/me`).subscribe({
          next: identity => { this.buyerCode.set(identity.buyerId); this.sellerCode.set(identity.sellerId); },
          error: () => { this.buyerCode.set(''); }
        });
        this.isLoading.set(false);
      },

      error: (error) => {
        console.error('Erro ao carregar perfil:', error);

        this.hasError.set(true);
        this.isLoading.set(false);
      },
    });
  }

  initials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part[0])
      .join('')
      .toUpperCase();
  }
}
