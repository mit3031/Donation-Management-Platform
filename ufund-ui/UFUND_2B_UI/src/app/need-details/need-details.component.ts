import { Component, Input } from '@angular/core';
import { Need } from '../need';

@Component({
  selector: 'app-need-details',
  standalone: false,
  templateUrl: './need-details.component.html',
  styleUrl: './need-details.component.css'
})
export class NeedDetailsComponent {
  @Input() need?: Need;
}
