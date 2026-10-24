import {
  AfterViewChecked,
  Component,
  ElementRef,
  ViewChild,
  inject
} from '@angular/core';
import { FormsModule } from '@angular/forms';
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
export class ChatComponent implements AfterViewChecked {
  @ViewChild('messageList') private messageList?: ElementRef<HTMLElement>;

  private readonly chatService = inject(ChatService);
  private shouldScroll = false;
  private requestSubscription?: Subscription;
  private elapsedSubscription?: Subscription;

  readonly clients = ['C001', 'C002'];
  readonly suggestions = [
    'Quel est mon solde ?',
    'Quels sont mes virements en attente ?',
    'Mon solde suffit-il pour payer mes virements en attente ?'
  ];

  selectedClient = this.clients[0];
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
        error: () => {
          this.messages = [...this.messages, {
            sender: 'assistant',
            text: 'La réponse prend trop de temps. Vérifiez que le serveur et Ollama sont lancés.'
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
}
