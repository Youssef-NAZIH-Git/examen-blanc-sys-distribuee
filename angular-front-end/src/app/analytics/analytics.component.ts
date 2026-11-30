import { Component, OnDestroy, OnInit, signal } from '@angular/core';
import { environment } from '../../environments/environment';
import { AuthService } from '../security/auth.service';

@Component({
  selector: 'app-analytics',
  templateUrl: './analytics.component.html'
})
export class AnalyticsComponent implements OnInit, OnDestroy {
  // signal : sinon la page n'est pas rafraichie par les messages SSE
  count = signal(0);
  total = signal(0);
  private abortController = new AbortController();

  constructor(private authService: AuthService) { }

  // fetch et non EventSource car EventSource ne peut pas envoyer le header Authorization
  async ngOnInit() {
    try {
      const response = await fetch(environment.backendHost + "/ANALYTICS-SERVICE/analytics", {
        headers: { Authorization: "Bearer " + await this.authService.getToken() },
        signal: this.abortController.signal
      });
      if (!response.ok) return;
      const reader = response.body!.pipeThrough(new TextDecoderStream()).getReader();
      let buffer = "";
      while (true) {
        const { value, done } = await reader.read();
        if (done) break;
        buffer += value;
        const lines = buffer.split("\n");
        buffer = lines.pop()!; // la derniere ligne est peut etre incomplete
        lines.filter(line => line.startsWith("data:")).forEach(line => {
          const stats = JSON.parse(line.substring(5));
          this.count.set(stats.count);
          this.total.set(stats.total);
        });
      }
    } catch (err) {
      console.log(err);
    }
  }

  ngOnDestroy() {
    this.abortController.abort();
  }
}
