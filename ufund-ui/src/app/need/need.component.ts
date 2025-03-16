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

  id: number = 0; 
  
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
      this.getID();
      this.getNeedIDs();  // if no funding basket, issue here
    }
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
        "status": status, "category": category} as Need).subscribe(response => 
          {this.logService.add(`NeedComponent: Added need with name=${newname}`), this.getNeeds("")});
    }
  

  getRole(): void {
    this.loginService.getRole().subscribe(role => this.role = role);
    this.logService.add(`NeedComponent: Subscribed to getRole`);
  }

  getID(): void {
    this.id = sessionStorage.getItem("id") as unknown as number;
  }

  deleteNeed(name: String, needid: number): void {
    // defensive check for extra help
    if (this.role != 2) {
      return;
    }

    // check if name is given
    name = name.trim();

    // if name does not exist than we cannot delete it
    if (!name) {
      return;
    }

    // attempt to delete
    this.needService.deleteNeed(name).subscribe(result => { 
      this.logService.add(`NeedComponent: `),
      this.getNeeds("")
      // safe to call even if need not in basket
      this.basketService.removeNeedFromBaskets(needid).subscribe()
    });
  }


  getNeedIDs(): void {
    this.basketService.getBasketNeedIDs(this.id).subscribe(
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
    this.basketService.addNeedToBasket(this.id, needId).
    subscribe(_ => 
      {
        this.getNeedIDs();
        this.needAddable(needId); 
        // Temp fix for sprint 3.
        this.getNeeds(""); 
      } 
    );
  }

}
