export interface WatchlistItem {
  id: number;
  symbol: string;
  addedAt: string;
}

export interface Watchlist {
  id: number;
  items: WatchlistItem[];
}
