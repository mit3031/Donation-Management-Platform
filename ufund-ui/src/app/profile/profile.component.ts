import { Component } from '@angular/core';
import { LoginService } from '../login.service';

@Component({
  selector: 'app-profile',
  standalone: false,
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent {
  
  username: String | null = null;
  role?: number;
  role_name?: string;
  balance?: number;

  constructor(
    private loginService: LoginService
  ) {}

  ngOnInit(): void {
    this.getSession();
    this.interpret_role();
  }

  getSession(): void {
    this.loginService.getUsername().subscribe(name => this.username = name);
    this.loginService.getRole().subscribe(role => this.role = role);
    this.loginService.getBalance().subscribe(balance => this.balance = balance);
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
