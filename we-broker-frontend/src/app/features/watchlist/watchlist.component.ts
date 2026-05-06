import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { WatchlistService } from '../../core/services/watchlist.service';
import { Watchlist } from '../../models/watchlist';
import { StockQuote } from '../../models/stock-quote';
import { StockCardComponent } from '../../shared/components/stock-card/stock-card.component';

@Component({
  selector: 'app-watchlist',
  standalone: true,
  imports: [CommonModule, FormsModule, StockCardComponent],
  templateUrl: './watchlist.component.html'
})
export class WatchlistComponent implements OnInit {
  watchlist?: Watchlist;
  quotes: StockQuote[] = [];
  loading = true;
  newSymbol: string = '';
  error = '';
  adding = false;

  constructor(private watchlistService: WatchlistService) {}

  ngOnInit(): void {
    this.loadWatchlist();
  }

  loadWatchlist(): void {
    this.loading = true;
    this.watchlistService.getWatchlist().subscribe({
      next: data => {
        this.watchlist = data;
        this.loadQuotes();
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load watchlist';
        this.loading = false;
      }
    });
  }

  loadQuotes(): void {
    this.watchlistService.getWatchlistWithQuotes().subscribe({
      next: data => {
        this.quotes = data.filter(s => s.price !== null);
      }
    });
  }

  addToWatchlist(): void {
    this.error = '';
    if (!this.newSymbol.trim()) {
      return;
    }

    this.adding = true;
    this.watchlistService.addToWatchlist(this.newSymbol.trim().toUpperCase()).subscribe({
      next: () => {
        this.newSymbol = '';
        this.loadWatchlist();
        this.adding = false;
      },
      error: err => {
        this.error = err.error.message || 'Failed to add to watchlist';
        this.adding = false;
      }
    });
  }

  getItemId(symbol: string): number {
    const item = this.watchlist?.items.find(i => i.symbol === symbol);
    return item?.id || 0;
  }

  removeFromWatchlist(itemId: number): void {
    if (confirm('Are you sure you want to remove this stock from watchlist?')) {
      this.watchlistService.removeFromWatchlist(itemId).subscribe({
        next: () => {
          this.loadWatchlist();
        },
        error: err => {
          this.error = err.error.message || 'Failed to remove from watchlist';
        }
      });
    }
  }
}
