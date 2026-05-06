import { OrderStatus } from '../enums/order-status';
import { OrderType } from '../enums/order-type';

export interface Order {
  id: number;
  userId: number;
  symbol: string;
  type: OrderType;
  status: OrderStatus;
  quantity: number;
  price: number;
  totalAmount: number;
  filledAt: string;
  createdAt: string;
}

export interface OrderRequest {
  symbol: string;
  type: OrderType;
  quantity: number;
}
