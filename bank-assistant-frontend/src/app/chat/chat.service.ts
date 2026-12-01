import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = `${environment.apiBaseUrl}/chat`;

  sendMessage(message: string, clientId: string): Observable<string> {
    return this.http.post(this.endpoint, { message, clientId }, {
      responseType: 'text'
    });
  }
}
