import { Component, OnDestroy, OnInit, signal } from '@angular/core';
import { environment } from '../../environments/environment';

@Component({
  selector: 'app-analytics',
  templateUrl: './analytics.component.html'
})
export class AnalyticsComponent implements OnInit, OnDestroy {
  // signal : sinon la page n'est pas rafraichie par les messages SSE
  count = signal(0);
  total = signal(0);
  private eventSource? : EventSource;

  ngOnInit() {
    this.eventSource = new EventSource(environment.backendHost + "/ANALYTICS-SERVICE/analytics");
    this.eventSource.onmessage = event => {
      const stats = JSON.parse(event.data);
      this.count.set(stats.count);
      this.total.set(stats.total);
    };
  }

  ngOnDestroy() {
    this.eventSource?.close();
  }
}
