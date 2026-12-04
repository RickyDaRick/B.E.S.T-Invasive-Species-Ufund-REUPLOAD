import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Need } from './need.model';
@Injectable({
  providedIn: 'root'
})
export class NeedService {
  private apiUrl = 'http://localhost:8080/ufund';

  constructor(private http: HttpClient) {}

  getNeeds(searchQuery?: string): Observable<Need[]> {
    let params = new HttpParams();
    if (searchQuery) {
      params = params.set('search', searchQuery);
    }
    return this.http.get<Need[]>(this.apiUrl, { params });
  }

  getNeed(id: number): Observable<Need> {
    return this.http.get<Need>(`${this.apiUrl}/${id}`);
  }

  updateNeed(id: number, need: Need): Observable<Need> {
    return this.http.put<Need>(`${this.apiUrl}/${id}`, need);
  }

  deleteNeed(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  vote(id: number, username: string): Observable<Need> {
    const params = new HttpParams().set('username', username);
    return this.http.post<Need>(`${this.apiUrl}/${id}/vote`, null, { params });
  }
    getProposals(username?: string, search?: string): Observable<Need[]> {
    let params = new HttpParams();
    if (username) {
      params = params.set('username', username);
    }
    if (search && search.trim()) {
      params = params.set('search', search.trim());
    }
    return this.http.get<Need[]>(`${this.apiUrl}/proposals`, { params });
  }

  approveNeed(id: number): Observable<Need> {
    return this.http.post<Need>(`${this.apiUrl}/${id}/approve`, null);
  }

  rejectNeed(id: number): Observable<Need> {
    return this.http.post<Need>(`${this.apiUrl}/${id}/reject`, null);
  }

  donate(id: number, amount: number): Observable<Need> {
    const params = new HttpParams().set('amount', amount);
    return this.http.post<Need>(`${this.apiUrl}/${id}/donate`, null, { params });
  }
}