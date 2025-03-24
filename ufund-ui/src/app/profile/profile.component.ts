import { Component } from '@angular/core';

@Component({
  selector: 'app-profile',
  standalone: false,
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent {
  
  username: string | null = null;
  role?: number;
  role_name?: string;

  ngOnInit(): void {
    this.getSession();
    this.interpret_role();
  }

  getSession(): void {
    this.username = sessionStorage.getItem("username");
    this.role = sessionStorage.getItem("role") as unknown as number;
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
