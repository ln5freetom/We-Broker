import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PortfolioService } from '../../core/services/portfolio.service';
import { Portfolio } from '../../models/portfolio';

@Component({
  selector: 'app-portfolio',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './portfolio.component.html'
})
export class PortfolioComponent implements OnInit {
  portfolio?: Portfolio;
  loading = true;

  constructor(private portfolioService: PortfolioService) {}

  ngOnInit(): void {
    this.loadPortfolio();
  }

  loadPortfolio(): void {
    this.loading = true;
    this.portfolioService.getPortfolio().subscribe({
      next: data => {
        this.portfolio = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  isPositive(value: number): boolean {
    return value >= 0;
  }

  getGainClass(value: number): string {
    return this.isPositive(value) ? 'table-success' : 'table-danger';
  }
}
