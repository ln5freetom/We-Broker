import { AccountStatus } from '../enums/account-status';

export interface Account {
  id: number;
  userId: number;
  cashBalance: number;
  status: AccountStatus;
  createdAt: string;
}

export interface DepositWithdrawRequest {
  amount: number;
}
