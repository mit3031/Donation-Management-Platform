import { Component } from '@angular/core';
import { NeedComponent } from './need/need.component';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  standalone: false,
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'Team_2b_or_not_2b';
  test = "test!";
}
