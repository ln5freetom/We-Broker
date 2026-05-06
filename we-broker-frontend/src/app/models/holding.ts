export interface Holding {
  id: number;
  symbol: string;
  quantity: number;
  averageCost: number;
  totalCost: number;
  currentPrice?: number;
  marketValue?: number;
  gainLoss?: number;
  gainLossPercent?: number;
  createdAt: string;
}
