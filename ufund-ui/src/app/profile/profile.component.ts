import { Component } from '@angular/core';
import { LoginService } from '../login.service';
import { LogService } from '../log.service';

@Component({
  selector: 'app-profile',
  standalone: false,
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})

/**
 * @fileoverview ProfileComponent holds the view of the user's profile.
 * It displays their name, role, and balance with fields to add or
 * remove balance of an input of their choice.
 * If they are not signed in, it gives a link to sign in.
 * @author Aidan Mayes Poduslo
 */
export class ProfileComponent {
  
  /** Attributes of the user */
  username: String | null = null;
  userId?: number;
  role?: number;
  role_name?: string;
  balance?: number;

  constructor(
    private loginService: LoginService,
    private logService: LogService
  ) {}

  ngOnInit(): void {
    this.getId();
    this.getSession();
    this.interpret_role();
  }

  /**
   * getSession updates the fields using subscribe calls
   */
  getSession(): void {
    this.loginService.getUsername().subscribe(name => this.username = name);
    this.loginService.getRole().subscribe(role => this.role = role);
    this.getBalance();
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
      this.loginService.getBalance(this.userId).subscribe(
        _ => this[`balance`] = sessionStorage.getItem("balance") as unknown as number
      );
    }
    
  }

  /**
   * addBalance adds the given balance to the user id stored
   * @param balance The amount of money we want to add
   */
  addBalance(balance: Number): void {
    if (this.userId) {
      this.loginService.addBalance(this.userId, balance).subscribe(
        _ => this.getBalance()
      );
    }
  }

  /**
   * deductBalance deducts the current balance from our user
   * @param balance The amount of money we want to remove
   */
  deductBalance(balance: Number): void {
    if (this.userId) {
      this.loginService.deductBalance(this.userId, balance).subscribe(
        _ => this.getBalance()
      );
    }
    
  }

  /**
   * interpret_role converts our current role to a word
   * to be displayed on our profile
   */
  interpret_role(): void {
    if (this.role) {
      if (this.role == 1) {
        this.role_name = "Helper";
      }
      if (this.role == 2) {
        this.role_name = "Admin";
      }
    }
  }
}
