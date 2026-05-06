import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Account, DepositWithdrawRequest } from '../../models/account';
import { Transaction } from '../../models/transaction';
import { Page } from '../../models/page';

@Injectable({
  providedIn: 'root'
})
export class AccountService {

  constructor(private http: HttpClient) { }

  getAccount(): Observable<Account> {
    return this.http.get<Account>('/api/accounts');
  }

  deposit(request: DepositWithdrawRequest): Observable<Account> {
    return this.http.post<Account>('/api/accounts/deposit', request);
  }

  withdraw(request: DepositWithdrawRequest): Observable<Account> {
    return this.http.post<Account>('/api/accounts/withdraw', request);
  }

  getTransactions(page: number = 0, size: number = 20): Observable<Page<Transaction>> {
    return this.http.get<Page<Transaction>>(`/api/transactions?page=${page}&size=${size}`);
  }
}
