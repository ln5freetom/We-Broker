import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { OrderService } from '../../core/services/order.service';
import { Order, OrderRequest } from '../../models/order';
import { Page } from '../../models/page';
import { OrderType } from '../../enums/order-type';
import { OrderStatus } from '../../enums/order-status';

@Component({
  selector: 'app-orders',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './orders.component.html'
})
export class OrdersComponent implements OnInit {
  orders?: Page<Order>;
  loading = true;
  error = '';
  placingOrder = false;

  orderType = OrderType;
  orderStatus = OrderStatus;

  newOrder: OrderRequest = {
    symbol: '',
    type: OrderType.BUY,
    quantity: 1
  };

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getOrders(0, 20).subscribe({
      next: data => {
        this.orders = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load orders';
        this.loading = false;
      }
    });
  }

  placeOrder(): void {
    this.error = '';
    if (!this.newOrder.symbol || this.newOrder.quantity <= 0) {
      this.error = 'Please enter valid symbol and quantity';
      return;
    }

    this.placingOrder = true;
    this.orderService.placeOrder(this.newOrder).subscribe({
      next: () => {
        this.loadOrders();
        this.newOrder = { symbol: '', type: OrderType.BUY, quantity: 1 };
        this.placingOrder = false;
      },
      error: err => {
        this.error = err.error.message || 'Failed to place order';
        this.placingOrder = false;
      }
    });
  }

  cancelOrder(id: number): void {
    if (confirm('Are you sure you want to cancel this order?')) {
      this.orderService.cancelOrder(id).subscribe({
        next: () => {
          this.loadOrders();
        },
        error: err => {
          this.error = err.error.message || 'Failed to cancel order';
        }
      });
    }
  }

  getStatusBadgeClass(status: OrderStatus): string {
    switch (status) {
      case OrderStatus.FILLED:
        return 'bg-success';
      case OrderStatus.PENDING:
        return 'bg-warning';
      case OrderStatus.REJECTED:
      case OrderStatus.CANCELED:
        return 'bg-danger';
      default:
        return 'bg-secondary';
    }
  }
}
