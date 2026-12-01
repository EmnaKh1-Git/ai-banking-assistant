import {
  AfterViewChecked,
  ChangeDetectorRef,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  inject
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, interval, Subscription, timeout } from 'rxjs';
import { ChatService } from './chat.service';

type Sender = 'user' | 'assistant';

interface ChatMessage {
  sender: Sender;
  text: string;
}

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './chat.component.html',
  styleUrl: './chat.component.css'
})
export class ChatComponent implements AfterViewChecked, OnDestroy {
  @ViewChild('messageList') private messageList?: ElementRef<HTMLElement>;

  private readonly chatService = inject(ChatService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private shouldScroll = false;
  private requestSubscription?: Subscription;
  private elapsedSubscription?: Subscription;

  readonly clients: { id: string; label: string }[] = [
    { id: 'C001', label: 'Client 001' },
    { id: 'C002', label: 'Client 002' }
  ];
  readonly suggestions = [
    'Quel est mon solde ?',
    'Quels sont mes virements en attente ?',
    'Mon solde suffit-il pour payer mes virements en attente ?'
  ];

  selectedClient: string = this.clients[0].id;
  draftMessage = '';
  isLoading = false;
  elapsedSeconds = 0;
  messages: ChatMessage[] = [];

  ngAfterViewChecked(): void {
    if (this.shouldScroll && this.messageList) {
      const element = this.messageList.nativeElement;
      element.scrollTop = element.scrollHeight;
      this.shouldScroll = false;
    }
  }

  ngOnDestroy(): void {
    this.requestSubscription?.unsubscribe();
    this.stopElapsedTimer();
  }

  sendMessage(): void {
    const message = this.draftMessage.trim();
    if (!message || this.isLoading) {
      return;
    }

    this.messages = [...this.messages, { sender: 'user', text: message }];
    this.draftMessage = '';
    this.isLoading = true;
    this.shouldScroll = true;
    this.elapsedSeconds = 0;
    this.startElapsedTimer();

    this.requestSubscription = this.chatService.sendMessage(message, this.selectedClient)
      .pipe(
        timeout(180_000),
        finalize(() => {
          this.requestSubscription = undefined;
          this.stopElapsedTimer();
          this.isLoading = false;
          this.shouldScroll = true;
          this.changeDetector.markForCheck();
        })
      )
      .subscribe({
        next: (answer) => {
          this.messages = [...this.messages, {
            sender: 'assistant',
            text: answer.trim() || 'Je n’ai pas reçu de réponse du serveur.'
          }];
          this.shouldScroll = true;
        },
        error: (error: unknown) => {
          const serverMessage = this.getServerErrorMessage(error);
          this.messages = [...this.messages, {
            sender: 'assistant',
            text: serverMessage
          }];
          this.shouldScroll = true;
        }
      });
  }

  cancelRequest(): void {
    if (!this.isLoading) {
      return;
    }

    this.requestSubscription?.unsubscribe();
    this.requestSubscription = undefined;
    this.stopElapsedTimer();
    this.isLoading = false;
    this.shouldScroll = true;
  }

  private startElapsedTimer(): void {
    this.elapsedSubscription = interval(1000).subscribe(() => {
      this.elapsedSeconds += 1;
      this.changeDetector.markForCheck();
    });
  }

  private stopElapsedTimer(): void {
    this.elapsedSubscription?.unsubscribe();
    this.elapsedSubscription = undefined;
  }

  useSuggestion(suggestion: string): void {
    if (this.isLoading) {
      return;
    }

    this.draftMessage = suggestion;
  }

  clearConversation(): void {
    if (this.isLoading) {
      return;
    }

    this.messages = [];
    this.draftMessage = '';
    this.shouldScroll = true;
  }

  trackMessage(index: number, message: ChatMessage): string {
    return `${message.sender}-${index}-${message.text}`;
  }

  private getServerErrorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 0) {
        return 'Impossible de joindre le serveur. Vérifiez qu’il est lancé sur le port 8081.';
      }
      if (error.status === 503) {
        return 'Le service Gemini est indisponible. Vérifiez la clé API et les quotas de votre compte.';
      }
      if (error.error && typeof error.error === 'object' && 'error' in error.error) {
        return String(error.error.error);
      }
    }
    return 'La réponse prend trop de temps. Réessayez dans quelques instants.';
  }
}
