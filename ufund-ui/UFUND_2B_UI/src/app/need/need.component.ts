import { Component } from '@angular/core';
import { Need } from '../need';
import { NEEDS } from '../mock_needs';
import { NgFor } from '@angular/common';

@Component({
  selector: 'app-need',
  standalone: false,
  templateUrl: './need.component.html',
  styleUrl: './need.component.css'
})
export class NeedComponent {
  Needs = NEEDS;
}

/* need-detail
<h2>{{need.name | uppercase }}</h2>
<div><span>id:</span>{{need.id}}</div>
<div><span>name:</span>{{need.name}}</div>
<div><span>quantity:</span>{{need.quantity}}</div>
<div><span>status:</span>{{need.status}}</div>
<div><span>category:</span>{{need.category}}</div>

<div>
    <label for="name">Need name: </label>
    <input id="name" [(ngModel)]="need.name" placeholder="name">
</div>
 */