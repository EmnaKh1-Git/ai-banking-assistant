import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = `${environment.apiBaseUrl}/chat`;

  sendMessage(message: string, clientId: string): Observable<string> {
    const params = new HttpParams()
      .set('message', message)
      .set('clientId', clientId);

    return this.http.get(this.endpoint, {
      params,
      responseType: 'text'
    });
  }
}
