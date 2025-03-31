import { Component } from '@angular/core';
import { NeedComponent } from './need/need.component';
import { Router } from '@angular/router';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  standalone: false,
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'Team 2b or not 2b';
  constructor(public router: Router) {} // Make router available in the template
  isDashboard(): boolean {
    return this.router.url.split('/').pop() === 'dashboard';
  }
}
