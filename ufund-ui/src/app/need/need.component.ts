import { Component, OnInit, Output } from '@angular/core';
import {FormsModule} from '@angular/forms';
import { Need } from '../need';
import { NgFor, NgIf, UpperCasePipe } from '@angular/common';
import { NeedService } from '../need.service';
import { LogService } from '../log.service';
import { LoginService } from '../login.service';
import { BasketService } from '../funding-basket/basket.service';
import { User } from '../login';

@Component({
  selector: 'app-need',
  standalone: false,
  templateUrl: './need.component.html',
  styleUrl: './need.component.css'
})
export class NeedComponent implements OnInit {

  needs: Need[] = [];  // Needs is a Need[] type that is empty  

  @Output() role?:Number;  // may be passed to the child
  
  // TODO: TEMP to change in sprint 3
  needIDs: Number[] = [];
  
  constructor(
    private needService: NeedService, 
    private logService: LogService, 
    private loginService: LoginService,
    private basketService: BasketService
  ) {}

  onSelect(need: Need): void {
    this.logService.add(`NeedComponent: Selected need with id:${need.needID} and name:${need.name}`);
  }

  ngOnInit(): void {
    this.getNeeds("");
    this.getRole();
    if (this.role==1) {
      this.getNeedIDs();
    }
  }

  getNeeds(name: String): void {
    this.needService.getNeeds(name).subscribe(needs => this.needs = needs); 
    this.logService.add(`NeedComponent: Subscribed to getNeeds with parameter ` + name);
  }


  getRole(): void {
    this.loginService.getRole().subscribe(role => this.role = role);
    this.logService.add(`NeedComponent: Subscribed to getRole`);
  }


  getNeedIDs(): void {
    this.basketService.getBasketNeedIDs(
      sessionStorage.getItem("id") as unknown as number).subscribe(
        ids => this.needIDs = ids);
  }

  needAddable(needid: number): boolean {
    if (this.needIDs.includes(needid)) {
      return false;
    }
    else {
      return true;
    }
  }


  addNeedToBasket(needId: number): void {
    this.basketService.addNeedToBasket(
      sessionStorage.getItem("id") as unknown as number, needId).subscribe(
        _ => {
          this.getNeedIDs();
          this.needAddable(needId); 
          // Temp fix for sprint 3.
          this.getNeeds(""); } 
      );
  }

}
