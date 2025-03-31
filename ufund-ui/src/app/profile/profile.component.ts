import { Component } from '@angular/core';
import { LoginService } from '../login.service';
import { LogService } from '../log.service';

@Component({
  selector: 'app-profile',
  standalone: false,
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent {
  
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

  getSession(): void {
    this.loginService.getUsername().subscribe(name => this.username = name);
    this.loginService.getRole().subscribe(role => this.role = role);
    if (this.userId)
    this.loginService.getBalance(this.userId).subscribe(balance => this.balance = balance);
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
      this.logService.add(`${this.userId}`);
      this.loginService.getBalance(this.userId).subscribe();
    }
    this.balance = sessionStorage.getItem("balance") as unknown as number;
  }

  addBalance(balance: Number): void {
    // this.getSession()
    this.loginService.addBalance(balance).subscribe();
    this.getSession();
  }

  deductBalance(balance: Number): void {
    this.loginService.deductBalance(balance).subscribe();
    this.getSession(); 
  }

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
