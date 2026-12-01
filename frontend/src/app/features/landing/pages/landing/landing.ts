import { Component, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AdsService } from '../../../ads/services/ads';
import { Ad } from '../../../ads/models/ad';
import { Header } from '../../../../shared/components/layout/header/header';
import { environment } from '../../../../../environments/environment';

@Component({ selector: 'app-landing', imports: [Header, RouterLink], templateUrl: './landing.html', styleUrl: './landing.scss' })
export class Landing implements OnInit {
  private readonly router = inject(Router);
  private readonly adsService = inject(AdsService);
  readonly recentAds = signal<Ad[]>([]);
  readonly isLoadingAds = signal(true);
  readonly adsError = signal(false);
  readonly sellerUrl = environment.sellerUrl;
  readonly categories = ['Eletrônicos', 'Computação', 'Livros', 'Casa', 'Moda', 'Outros'];

  ngOnInit(): void { this.loadRecentAds(); }
  loadRecentAds(): void {
    this.isLoadingAds.set(true);
    this.adsError.set(false);
    this.adsService.getAds(0, 4, undefined, undefined, 'VENDA', 'DISPONIVEL').subscribe({
      next: r => { this.recentAds.set(r.content.filter(ad => ad.tipo === 'VENDA')); this.isLoadingAds.set(false); },
      error: () => { this.adsError.set(true); this.isLoadingAds.set(false); }
    });
  }
  search(term: string): void { this.router.navigate(['/ads'], { queryParams: term.trim() ? {search:term.trim()} : {} }); }
  openCategory(category: string): void { this.router.navigate(['/ads'], { queryParams: { category } }); }
  openAd(id: number): void { this.router.navigate(['/ads', id]); }
  formatPrice(ad: Ad): string { return ad.preco === null ? 'Consulte o preço' : ad.preco.toLocaleString('pt-BR', {style:'currency',currency:'BRL'}); }
}
