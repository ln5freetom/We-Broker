import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PortfolioService } from '../../core/services/portfolio.service';
import { Portfolio } from '../../models/portfolio';
import { AccountService } from '../../core/services/account.service';
import { Account } from '../../models/account';
import { WatchlistService } from '../../core/services/watchlist.service';
import { StockQuote } from '../../models/stock-quote';
import { StockCardComponent } from '../../shared/components/stock-card/stock-card.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, StockCardComponent],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  portfolio?: Portfolio;
  account?: Account;
  watchlistQuotes: StockQuote[] = [];
  loading = true;

  constructor(
    private portfolioService: PortfolioService,
    private accountService: AccountService,
    private watchlistService: WatchlistService
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;

    this.portfolioService.getPortfolio().subscribe({
      next: data => this.portfolio = data,
      complete: () => {
        this.loading = false;
      }
    });

    this.accountService.getAccount().subscribe({
      next: data => this.account = data
    });

    this.watchlistService.getWatchlistWithQuotes().subscribe({
      next: data => this.watchlistQuotes = data.filter(s => s.price !== null)
    });
  }

  isPositive(value: number): boolean {
    return value >= 0;
  }

  getGainClass(value: number): string {
    return this.isPositive(value) ? 'text-success' : 'text-danger';
  }
}
