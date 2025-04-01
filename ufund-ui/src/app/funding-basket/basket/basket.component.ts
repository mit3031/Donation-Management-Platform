import { Component, OnInit } from '@angular/core';
import { LoginService } from '../../login.service';
import { LogService } from '../../log.service';
import { Need } from '../../need';
import { BasketService } from '../basket.service';
import { AppRoutingModule } from '../../app-routing.module';

@Component({
  selector: 'app-basket',
  standalone: false,
  templateUrl: './basket.component.html',
  styleUrl: './basket.component.css'
})

/**
 * @fileoverview BasketComponent holds the view of the user's basket.
 * When the user is not signed in, nothing appears for them. 
 * When a manager is signed in, a message saying they
 * cannot access a funding basket is displayed.
 * When a helper is logged in, their basket is shown 
 * (or a message if no needs exist in their basket)
 * @author Aidan Mayes Poduslo
 */
export class BasketComponent implements OnInit {

  /** Fields of the current user */
  userId?: number
  userBal?: number
  role?: Number;

  /** Holds the current needs in the user's basket */
  needs: Need[] = [];

  /** Boolean if we need to see the history */
  seeHist: boolean = false;

  /** List of Strings, where each String is an element in the history */
  history: String[] = [];
  
  /** Selected attributes of our need */
  selectedName?: String;
  selectedId?: number;
  selectedNeed?: Need;

  constructor(
    private logService: LogService,
    private loginService: LoginService,
    private basketService: BasketService
  ) {}

  ngOnInit(): void {
    this.getRole();
    this.getId();
    this.getBalance();
    this.getBasket("");
  }

  /**
   * getRole subscribes to the loginService to get the user's role
   */
  getRole(): void {
    this.loginService.getRole().subscribe(role => this.role = role);
  //  this.logService.add(`BasketComponent: Subscribed to getRole`);
  }

  /**
   * getId gets the id from session storage
   */
  getId(): void {
    this.userId = sessionStorage.getItem("id") as unknown as number;
  }

  /**
   * getBalance gets the user's balance from session storage
   */
  getBalance(): void {
    if (this.userId != null) {
      this.loginService.getBalance(this.userId).subscribe();
    }
    this.userBal = sessionStorage.getItem("balance") as unknown as number;
  }

  /**
   * getBasket subscribes to the corresponding basket service
   * @param name name is the search term of the basket, when blank
   *     we get the full basket contents
   * @returns 
   */
  getBasket(name: String): void {
    // if we are not logged in (no userId) or 
    // we are not a helper we do not have a basket
    if (!this.userId || this.role != 1) {
      return;
    }
    this.basketService.getBasketNeeds(this.userId,name).subscribe(
      needs => this.needs = needs);
  }

  /**
   * removeNeed checks if the user id exists first before subscribing
   * to the corresponding basketService function
   * @param needid the need id we search for
   * @returns 
   */
  removeNeed(needid: number): void {
    if (!this.userId) {
      return;
    }
    this.basketService.removeNeedFromBasket(this.userId, needid).subscribe(
      _ => this.getBasket("")
    );
  }

  /**
   * Purchasing needs in our funding basket is done one at a time.
   * @param needid the id of the need we want to purchase
   * @param quantity amount of that need we want to buy
   * @returns 
   */
  purchaseNeed(needid: number, quantity: number): void {
    if (!this.userId) {
      return;
    }
    this.basketService.purchaseNeedinBasket(this.userId, needid, quantity).subscribe(
      _ => {
        this.getBalance();
      }
    );
    
  }

  /**
   * openPurchase sets the selectedNeed accordngly.
   * Then, the html detects that our selectedNeed
   * isnt blank and opens our menu to purchase that need.
   * @param need the need we want to purchase
   */
  openPurchase(need: Need): void {
    this.selectedNeed = need;
    // ensure our balance is updated before we purchase
    this.getBalance();
  }

  /**
   * closePurchase removes the selected need that
   * determines whether the menu to purchase
   * a need is displayed. 
   */
  closePurchase(): void {
    this.selectedNeed = undefined;
  }

  /**
   * loadHistory calls the basket service to get the
   * current user history. We take the most recent 10
   * entries to save space.
   */
  loadHistory(): void {
    if (this.userId) {
      this.basketService.getPurchaseHistory(this.userId).subscribe(
      history => this.history = history.slice(-10));
    }
  }

  /**
   * seeHistory enables our boolean flag in seeing the history
   */
  seeHistory(): void {
    this.seeHist = true;
  }

  /**
   * disableHistory disables our boolean flag in seeing the history
   */
  disableHistory(): void {
    this.seeHist = false;
  }

}
