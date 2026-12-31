import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Poll } from '../models/poll.model';

@Injectable({
  providedIn: 'root',
})
export class PollService {
  private baseUrl = 'http://localhost:8080/api/polls';

  private http = inject(HttpClient);

  getPolls(): Observable<Poll[]> {
    return this.http.get<Poll[]>(`${this.baseUrl}/all`);
  }

  createPoll(poll: Poll): Observable<Poll> {
    return this.http.post<Poll>(this.baseUrl, poll);
  }

  doVote(pollId: number, optionIndex: number): Observable<void> {
    const url = `${this.baseUrl}/vote`;
    return this.http.post<void>(url, { pollId, optionIndex });
  }

  deletePoll(pollId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${pollId}`);
  }

  getSavedPolls(): Observable<Poll[]> {
    return this.http.get<Poll[]>(`${this.baseUrl}/saved`);
  }

  savePoll(pollId: number): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${pollId}/save`, null);
  }

  unsavePoll(pollId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${pollId}/save`);
  }
}
