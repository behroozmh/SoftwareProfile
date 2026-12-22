import { Injectable, signal } from '@angular/core';

export type NotificationKind = 'success' | 'error' | 'info';

export interface AppNotification {
  kind: NotificationKind;
  message: string;
  traceId?: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly notification = signal<AppNotification | null>(null);

  show(message: string, kind: NotificationKind = 'info', traceId?: string): void {
    this.notification.set({ message, kind, traceId });
  }

  success(message: string): void {
    this.show(message, 'success');
  }

  error(message: string, traceId?: string): void {
    this.show(message, 'error', traceId);
  }

  info(message: string): void {
    this.show(message, 'info');
  }

  clear(): void {
    this.notification.set(null);
  }
}
