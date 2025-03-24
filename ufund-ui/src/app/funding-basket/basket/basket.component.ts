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

  userId?: Number

  /** holds the current needs in the user's basket */
  needs: Need[] = [];

  role?: Number;

  constructor(
    private logService: LogService,
    private loginService: LoginService,
    private basketService: BasketService
  ) {}

  ngOnInit(): void {
    this.getRole();
    this.getId();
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

}
