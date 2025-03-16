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
export class BasketComponent implements OnInit {

  userId?: Number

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

  getRole(): void {
    this.loginService.getRole().subscribe(role => this.role = role);
    this.logService.add(`BasketComponent: Subscribed to getRole`);
  }

  getId(): void {
    this.userId = sessionStorage.getItem("id") as unknown as number;
  }

  getBasket(name: String): void {
    // if we are not logged in (no userId) or 
    // we are not a helper we do not have a basket
    if (!this.userId || this.role != 1) {
      return;
    }
    this.basketService.getBasketNeeds(this.userId,name).subscribe(
      needs => this.needs = needs);
  }

  removeNeed(needid: number): void {
    if (!this.userId) {
      return;
    }
    this.basketService.removeNeedFromBasket(this.userId, needid).subscribe(
      _ => this.getBasket("")
    );
  }

}
