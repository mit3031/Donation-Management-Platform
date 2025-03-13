import { Component, OnInit } from '@angular/core';
import {FormsModule} from '@angular/forms';
import { Need } from '../need';
import { NgFor, NgIf, UpperCasePipe } from '@angular/common';
import { NeedService } from '../need.service';
import { LogService } from '../log.service';

@Component({
  selector: 'app-need',
  standalone: false,
  templateUrl: './need.component.html',
  styleUrl: './need.component.css'
})
export class NeedComponent implements OnInit {

  selectedNeed?: Need; // sets type of argument selectedNeed to Need. 

  needs: Need[] = [];  // Needs is a Need[] type that is empty  

  constructor(private needService: NeedService, 
    private logService: LogService) {}

  onSelect(need: Need): void {
    this.selectedNeed = need;
    // TODO: Add id when model has it. 
    this.logService.add(`NeedComponent: Selected need with name:${need.name}`);
  }

  ngOnInit(): void {
    this.getNeeds("");
  }

  getNeeds(name: String): void {
    this.needService.getNeeds(name).subscribe(needs => this.needs = needs); 
    this.logService.add(`NeedComponent: Subscribed to getNeeds with parameter ` + name);
  }

  addNeed(newname: String, quantity: number, 
    price: number, status: number, category: string): void {
      // we must trim each of these
      newname = newname.trim();
      category = category.trim();

      // if name does not exist then it may break when we try and create it
      if (!newname) {
        return;
      }
      // controller should check if a need exists already. 

      // doesn't need to subscribe, instead refresh getNeeds.
      this.needService.addNeed({"name": newname, 
        "quantity": quantity, "price": price, 
        "status": status, "category": category} as Need).subscribe(response => {console.log(response)});
      this.getNeeds("");
    }
  
}

/*
Needs: Need[] = []  // Needs is a Need[] type that is empty
  selectedNeed?: Need; // sets type of argument selectedNeed to Need. 

  constructor(private needService: NeedService) {}

  onSelect(need: Need): void {
    this.selectedNeed = need;
  }

  ngOnInit(): void {
    this.getNeeds;
  }

  getNeeds(): void {
    this.needService.getNeeds().subscribe(needs => this.Needs = needs); 
  }
<ul class="need">
    <li *ngFor="let need of Needs">
        <button [class.selected]="need === selectedNeed" 
        type="button" (click)="onSelect(need)">
            <span class="name">{{need.name}}</span>
        </button>
    </li>
</ul>

<app-need-details [need]="selectedNeed"></app-need-details>


need-detail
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

            <span class="name">{{need.name}}</span>
            <span class="quantity">{{need.quantity}}</span>
            <span class="price">{{need.price}}</span>
            <span class="status">{{need.status}}</span>
            <span class="category">{{need.category}}</span>
 */