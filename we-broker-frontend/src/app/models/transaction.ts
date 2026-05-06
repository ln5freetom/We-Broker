import { TransactionType } from '../enums/transaction-type';

export interface Transaction {
  id: number;
  type: TransactionType;
  amount: number;
  balanceAfter: number;
  symbol?: string;
  description: string;
  createdAt: string;
}
