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

/**
 * @fileoverview NeedComponent holds the view of the Cupboard.
 * It displays all items in the cupboard, with search functionality.
 * Helpers can add a need here to their funding basket.
 * Managers can remove a need and add a new need here.
 * @author Aidan Mayes Poduslo
 */
export class NeedComponent implements OnInit {

  needs: Need[] = [];  // Needs is a Need[] type that is empty  

  @Output() role?:Number;  // may be passed to the child
  
  /** NeedIDs in the current user's funding basket */
  needIDs: Number[] = [];

  /** userId of the current user */
  id: number = 0; 
  
  constructor(
    private needService: NeedService, 
    private logService: LogService, 
    private loginService: LoginService,
    private basketService: BasketService
  ) {}

  /**
   * onSelect is ran when a need is selected in the html 
   * view we are directed to the need-details component.
   * This logs the select. 
   * @param need Need selected
   */
  onSelect(need: Need): void {
  //  this.logService.add(`NeedComponent: Selected need with id:${need.needID} and name:${need.name}`);
  }

  ngOnInit(): void {
    this.getNeeds("");
    this.getRole();
    if (this.role==1) {
      this.getID();
      this.getNeedIDs();  // if no funding basket, issue here
    }
  }

  /**
   * getNeeds gets updates from the needService that checks the 
   * current needs in the cupboard.
   * @param name a search term (if blank all needs returned)
   */
  getNeeds(name: String): void {
    this.needService.getNeeds(name).subscribe(needs => this.needs = needs); 
  //  this.logService.add(`NeedComponent: Subscribed to getNeeds with parameter ` + name);
  }

  /**
   * addNeed takes input from the manager's text fields. 
   * These fields are passed as a new need to our service call
   * @param newname name of our new need
   * @param quantity number of items
   * @param price dollar price of our need
   * @param status 0 if unfulfilled, 1 if fulfilled
   * @param category type of need
   * @returns 
   */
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
        {
          if (response) {
            this.logService.add(`Added need with name=${newname}`)
          }
          this.getNeeds("")
        });
  }
  
  /**
   * getRole subscribes to the loginService to get the user's role
   */
  getRole(): void {
    this.loginService.getRole().subscribe(role => this.role = role);
 //   this.logService.add(`NeedComponent: Subscribed to getRole`);
  }

  /**
   * getId gets the id from session storage
   */
  getID(): void {
    this.id = sessionStorage.getItem("id") as unknown as number;
  }

  /**
   * deleteNeed takes the need name and the need id from the html page. 
   * @param name The name is sent to be deleted from our cupboard.
   * @param needid The needid is removed from all of our baskets
   * @returns 
   */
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
    //  this.logService.add(`NeedComponent: `),
      this.getNeeds("")
      // safe to call even if need not in basket
      this.basketService.removeNeedFromBaskets(needid).subscribe()
    });
  }

  /**
   * getNeedIDs gets the id's from our service call and puts them
   * into the id field
   */
  getNeedIDs(): void {
    this.basketService.getBasketNeedIDs(this.id).subscribe(
        ids => this.needIDs = ids);
  }

  /**
   * needAddable checks if the need is in our basket
   * @param needid the id of the need to check
   * @returns true if need can be added, false if not
   */
  needAddable(needid: number): boolean {
    if (this.needIDs.includes(needid)) {
      return false;
    }
    else {
      return true;
    }
  }

  /**
   * addNeedToBasket adds the given need to our basket from the cupboard
   * @param needId id of the need to be added
   */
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
