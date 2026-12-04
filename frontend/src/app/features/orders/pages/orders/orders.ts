import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, combineLatest, map, Observable, of, startWith, Subject, switchMap } from 'rxjs';

import { Header } from '../../../../shared/components/layout/header/header';
import { AuthService } from '../../../auth/services/auth';
import { Order, OrdersService } from '../../services/orders';

type OrdersView =
  | { kind: 'loading' }
  | { kind: 'list'; orders: Order[] }
  | { kind: 'detail'; order: Order }
  | { kind: 'unavailable' }
  | { kind: 'error' };

const statusLabels: ReadonlyMap<string, string> = new Map([
  ['PENDENTE_PAGAMENTO', 'Pendente'],
  ['PAGO', 'Pago'],
  ['RECUSADO', 'Recusado'],
  ['CANCELADO', 'Cancelado'],
]);

@Component({
  selector: 'app-orders',
  imports: [Header, RouterLink],
  templateUrl: './orders.html',
  styleUrl: './orders.scss',
})
export class Orders {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  private readonly ordersService = inject(OrdersService);
  private readonly reload = new Subject<void>();
  private readonly currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

  readonly isDetail = this.route.snapshot.paramMap.has('id');
  readonly view = toSignal(
    combineLatest([this.route.paramMap, this.reload.pipe(startWith(undefined))]).pipe(
      switchMap(([params]) => this.load(params.get('id'))),
    ),
    { initialValue: { kind: 'loading' } satisfies OrdersView },
  );

  refresh(): void {
    this.reload.next();
  }

  statusLabel(status: string): string {
    return statusLabels.get(status) ?? status;
  }

  formatTotal(total: number): string {
    return this.currency.format(total);
  }

  private load(idParam: string | null): Observable<OrdersView> {
    const id = Number(idParam);
    if (idParam !== null && (!/^\d+$/.test(idParam) || !Number.isSafeInteger(id) || id < 1)) {
      return of({ kind: 'unavailable' });
    }

    const request: Observable<OrdersView> = idParam === null
      ? this.ordersService.list().pipe(map((orders) => ({ kind: 'list', orders })))
      : this.ordersService.get(id).pipe(map((order) => ({ kind: 'detail', order })));

    return request.pipe(
      startWith({ kind: 'loading' } as const),
      catchError((error: HttpErrorResponse): Observable<OrdersView> => {
        if (error.status === 401) {
          this.auth.logout();
          void this.router.navigate(['/login'], {
            queryParams: { returnUrl: idParam === null ? '/pedidos' : `/pedidos/${id}` },
          });
        }
        if (idParam !== null && (error.status === 403 || error.status === 404)) {
          return of({ kind: 'unavailable' });
        }
        return of({ kind: 'error' });
      }),
    );
  }
}
