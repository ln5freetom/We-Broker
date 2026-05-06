import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AccountService } from '../../core/services/account.service';
import { Account } from '../../models/account';

@Component({
  selector: 'app-account',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './account.component.html'
})
export class AccountComponent implements OnInit {
  account?: Account;
  amount: number = 0;
  loading = false;
  error = '';
  success = '';

  constructor(private accountService: AccountService) {}

  ngOnInit(): void {
    this.loadAccount();
  }

  loadAccount(): void {
    this.accountService.getAccount().subscribe({
      next: data => this.account = data
    });
  }

  deposit(): void {
    if (this.amount <= 0) {
      this.error = 'Amount must be greater than 0';
      return;
    }
    this.performTransaction(() => this.accountService.deposit({ amount: this.amount }));
  }

  withdraw(): void {
    if (this.amount <= 0) {
      this.error = 'Amount must be greater than 0';
      return;
    }
    this.performTransaction(() => this.accountService.withdraw({ amount: this.amount }));
  }

  private performTransaction(action: () => any): void {
    this.error = '';
    this.success = '';
    this.loading = true;

    action().subscribe({
      next: (data : any) => {
        this.account = data;
        this.amount = 0;
        this.success = 'Transaction completed successfully';
        this.loading = false;
      },
      error: (err : any) => {
        this.error = err.error.message || 'Transaction failed';
        this.loading = false;
      }
    });
  }
}
