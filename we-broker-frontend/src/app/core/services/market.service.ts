import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { StockQuote } from '../../models/stock-quote';

@Injectable({
  providedIn: 'root'
})
export class MarketService {

  constructor(private http: HttpClient) { }

  getQuote(symbol: string): Observable<StockQuote> {
    return this.http.get<StockQuote>(`/api/market/quote/${symbol}`);
  }

  search(keyword: string): Observable<StockQuote[]> {
    return this.http.get<StockQuote[]>(`/api/market/search?keyword=${keyword}`);
  }
}
