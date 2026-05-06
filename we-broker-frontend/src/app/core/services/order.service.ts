import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Order, OrderRequest } from '../../models/order';
import { Page } from '../../models/page';

@Injectable({
  providedIn: 'root'
})
export class OrderService {

  constructor(private http: HttpClient) { }

  placeOrder(request: OrderRequest): Observable<Order> {
    return this.http.post<Order>('/api/orders', request);
  }

  getOrders(page: number = 0, size: number = 20): Observable<Page<Order>> {
    return this.http.get<Page<Order>>(`/api/orders?page=${page}&size=${size}`);
  }

  getOrder(id: number): Observable<Order> {
    return this.http.get<Order>(`/api/orders/${id}`);
  }

  cancelOrder(id: number): Observable<void> {
    return this.http.delete<void>(`/api/orders/${id}`);
  }
}
