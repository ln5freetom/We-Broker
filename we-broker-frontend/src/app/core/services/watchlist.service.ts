import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Watchlist } from '../../models/watchlist';
import { StockQuote } from '../../models/stock-quote';

@Injectable({
  providedIn: 'root'
})
export class WatchlistService {

  constructor(private http: HttpClient) { }

  getWatchlist(): Observable<Watchlist> {
    return this.http.get<Watchlist>('/api/watchlist');
  }

  getWatchlistWithQuotes(): Observable<StockQuote[]> {
    return this.http.get<StockQuote[]>('/api/watchlist/quotes');
  }

  addToWatchlist(symbol: string): Observable<Watchlist> {
    return this.http.post<Watchlist>(`/api/watchlist?symbol=${symbol}`, {});
  }

  removeFromWatchlist(itemId: number): Observable<void> {
    return this.http.delete<void>(`/api/watchlist/${itemId}`);
  }
}
