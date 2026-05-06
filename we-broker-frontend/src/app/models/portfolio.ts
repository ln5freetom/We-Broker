import { Holding } from './holding';

export interface Portfolio {
  id: number;
  userId: number;
  holdings: Holding[];
  totalCost: number;
  currentValue: number;
  totalGainLoss: number;
  gainLossPercent: number;
  createdAt: string;
}
