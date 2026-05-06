import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AccountService } from '../../core/services/account.service';
import { Transaction } from '../../models/transaction';
import { Page } from '../../models/page';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transactions.component.html'
})
export class TransactionsComponent implements OnInit {
  transactions?: Page<Transaction>;
  loading = true;
  error = '';

  constructor(private accountService: AccountService) {}

  ngOnInit(): void {
    this.loadTransactions();
  }

  loadTransactions(): void {
    this.loading = true;
    this.accountService.getTransactions(0, 50).subscribe({
      next: data => {
        this.transactions = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load transactions';
        this.loading = false;
      }
    });
  }

  getTypeClass(type: string): string {
    switch (type) {
      case 'DEPOSIT':
        return 'text-success';
      case 'BUY':
        return 'text-danger';
      case 'WITHDRAWAL':
      case 'SELL':
        return 'text-warning';
      default:
        return '';
    }
  }
}
