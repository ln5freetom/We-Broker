import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { StockQuote } from '../../../models/stock-quote';

@Component({
  selector: 'app-stock-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './stock-card.component.html'
})
export class StockCardComponent {
  @Input() stock!: StockQuote;

  isPositiveChange(): boolean {
    return (this.stock.change || 0) >= 0;
  }

  getChangeClass(): string {
    return this.isPositiveChange() ? 'text-success' : 'text-danger';
  }
}
