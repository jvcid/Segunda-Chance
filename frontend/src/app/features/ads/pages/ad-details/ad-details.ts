import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { Ad } from '../../models/ad';
import { AdsService } from '../../services/ads';

import { AuthService } from '../../../auth/services/auth';
import { CheckoutService } from '../../../orders/services/checkout';
import { RequestsService } from '../../../requests/services/requests';

import { Header } from '../../../../shared/components/layout/header/header';

@Component({
  selector: 'app-ad-details',
  imports: [Header, RouterLink, ReactiveFormsModule],
  templateUrl: './ad-details.html',
  styleUrl: './ad-details.scss',
})
export class AdDetails implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  private readonly adsService = inject(AdsService);

  private readonly authService = inject(AuthService);
  private readonly checkoutService = inject(CheckoutService);

  private readonly requestsService = inject(RequestsService);

  private readonly fb = inject(FormBuilder);

  readonly ad = signal<Ad | null>(null);

  readonly isLoading = signal(true);
  readonly hasError = signal(false);

  readonly isLoggedIn = this.authService.isLoggedIn;
  readonly isStartingCheckout = signal(false);
  readonly checkoutError = signal('');

  readonly showRequestForm = signal(false);

  readonly isSendingRequest = signal(false);

  readonly requestSuccess = signal(false);

  readonly requestError = signal('');

  readonly requestForm = this.fb.nonNullable.group({
    mensagem: ['', [Validators.required, Validators.maxLength(500)]],
  });

  ngOnInit(): void {
    this.loadAd();
  }

  loadAd(): void {
    const idParam = this.route.snapshot.paramMap.get('id');

    if (!idParam) {
      this.router.navigate(['/404']);
      return;
    }

    const id = Number(idParam);

    if (Number.isNaN(id)) {
      this.router.navigate(['/404']);
      return;
    }

    this.isLoading.set(true);
    this.hasError.set(false);

    this.adsService.getAdById(id).subscribe({
      next: (response) => {
        if (response.tipo !== 'VENDA') {
          this.router.navigate(['/ads']);
          return;
        }
        this.ad.set(response);

        this.isLoading.set(false);
      },

      error: (error) => {
        this.isLoading.set(false);

        if (error.status === 404) {
          this.router.navigate(['/404']);
          return;
        }

        this.hasError.set(true);
      },
    });
  }

  formatPrice(ad: Ad): string {
    if (ad.preco === null) {
      return 'Preço não informado';
    }

    return ad.preco.toLocaleString('pt-BR', {
      style: 'currency',
      currency: 'BRL',
    });
  }

  buy(): void {
    const currentAd = this.ad();

    if (!currentAd || currentAd.status !== 'DISPONIVEL' || this.isStartingCheckout()) {
      return;
    }

    if (!this.authService.isAuthenticated()) {
      this.redirectToLogin(currentAd.id);
      return;
    }

    this.checkoutError.set('');
    this.isStartingCheckout.set(true);

    this.checkoutService
      .start({ anuncioId: currentAd.id })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isStartingCheckout.set(false)),
      )
      .subscribe({
        next: (response) => {
          const url = URL.parse(response?.checkoutUrl ?? '');

          if (!url || (url.protocol !== 'https:' && url.protocol !== 'http:')) {
            this.checkoutError.set('Não foi possível abrir o checkout. Tente novamente.');
            return;
          }

          window.location.assign(url.href);
        },
        error: (error: HttpErrorResponse) => {
          if (error.status === 401) {
            this.authService.logout();
            this.redirectToLogin(currentAd.id);
            return;
          }

          this.checkoutError.set(
            error.error?.message || 'Não foi possível iniciar a compra. Tente novamente.',
          );
        },
      });
  }

  requestItem(): void {
    const currentAd = this.ad();

    if (!currentAd) {
      return;
    }

    if (!this.isLoggedIn()) {
      this.redirectToLogin(currentAd.id);
      return;
    }

    this.requestSuccess.set(false);
    this.requestError.set('');

    this.showRequestForm.set(true);
  }

  cancelRequest(): void {
    this.showRequestForm.set(false);

    this.requestForm.reset({
      mensagem: '',
    });

    this.requestError.set('');
  }

  sendRequest(): void {
    const currentAd = this.ad();

    if (!currentAd) {
      return;
    }

    if (!this.isLoggedIn()) {
      this.redirectToLogin(currentAd.id);
      return;
    }

    if (this.requestForm.invalid) {
      this.requestForm.markAllAsTouched();
      return;
    }

    const mensagem = this.requestForm.controls.mensagem.value.trim();

    if (!mensagem) {
      return;
    }

    this.isSendingRequest.set(true);
    this.requestError.set('');

    this.requestsService
      .create({
        anuncioId: currentAd.id,
        mensagem,
      })
      .subscribe({
        next: () => {
          this.isSendingRequest.set(false);

          this.showRequestForm.set(false);

          this.requestSuccess.set(true);

          this.requestForm.reset({
            mensagem: '',
          });
        },

        error: (error) => {
          console.error('Erro ao criar solicitação:', error);

          this.isSendingRequest.set(false);

          if (error.status === 401 || error.status === 403) {
            this.redirectToLogin(currentAd.id);
            return;
          }

          this.requestError.set(error.error?.message ?? 'Não foi possível enviar sua solicitação.');
        },
      });
  }

  private redirectToLogin(adId: number): void {
    this.router.navigate(['/login'], { queryParams: { returnUrl: `/ads/${adId}` } });
  }
}
