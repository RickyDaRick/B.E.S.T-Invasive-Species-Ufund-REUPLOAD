import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, of, tap } from 'rxjs';

export interface User {
  username: string;
  role: 'user' | 'manager';
  basket?: number[];
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/users';
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {
    this.checkSession().subscribe();
  }
  checkSession(): Observable<User | null> {
    return this.http.get<User>(`${this.apiUrl}/me`, { withCredentials: true }).pipe(
      tap(user => this.currentUserSubject.next(user)),
      catchError(() => {
        this.currentUserSubject.next(null);
        return of(null);
      })
    );
  }

  login(username: string, pin: string): Observable<User> {
    return this.http.post<User>(
      `${this.apiUrl}/login`,
      { username, pin },
      { withCredentials: true }
    ).pipe(
      tap(user => {
        if (user) {
          this.currentUserSubject.next(user);
        }
      })
    );
  }

  register(username: string, pin: string, role: 'user' | 'manager'): Observable<User> {
    return this.http.post<User>(
      `${this.apiUrl}/register`,
      { username, pin, role },
      { withCredentials: true }
    );
  }

  logout(): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}/logout`,
      {},
      { withCredentials: true }
    ).pipe(
      tap(() => this.currentUserSubject.next(null)),
      catchError(() => {
        this.currentUserSubject.next(null);
        return of(undefined);
      })
    );
  }
  isLoggedIn(): boolean {
    return this.currentUserSubject.value !== null;
  }
  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }
  saveBasket(basket: number[]): Observable<User> {
    const user = this.getCurrentUser();
    if (!user) throw new Error('A user must be logged in to save a basket');
    const updated = { ...user, basket };

    return this.http.put<User>(
      `${this.apiUrl}/${encodeURIComponent(user.username)}/basket`,
      updated,
      { withCredentials: true }
    ).pipe(
      tap(savedUser => this.currentUserSubject.next(savedUser))
    );
  }
  saveBasketAmount(needId: number, amount: number): Observable<void> {
    const user = this.getCurrentUser();
    if (!user) throw new Error('A user must be logged in to save an amount');
    return this.http.put<void>(
      `${this.apiUrl}/${encodeURIComponent(user.username)}/basket/${needId}?amount=${amount}`,
      null,
      { withCredentials: true }
    );
  }
  getBasketAmounts(): Observable<Record<number, number>> {
    const user = this.getCurrentUser();
    if (!user) throw new Error('A user must be logged in to load amounts');
    return this.http.get<Record<number, number>>(
      `${this.apiUrl}/${encodeURIComponent(user.username)}/basket/amounts`,
      { withCredentials: true }
    );
  }
}