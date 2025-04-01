import { Component, OnInit } from '@angular/core';
import { LoginService } from '../login.service';

@Component({
  selector: 'app-dashboard',
  standalone: false,
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})

/**
 * @fileoverview DashboardComponent holds the links
 * to the rest of the website.
 * It tracks whether the user is a role, as only
 * helpers can access the funding basket and the profile.
 * @author Aidan Mayes Poduslo
 */
export class DashboardComponent implements OnInit {
  
  isHelper: Boolean = false;

  constructor(
    private loginService: LoginService
  ) {}

  ngOnInit(): void {
    this.getRole();
  }

  /**
   * getRole subscribes to the loginService to get the user's role
   * and updates the isHelper flag accordingly
   */
  getRole(): void {
    this.loginService.getRole().subscribe(role => 
      {if (role && role == 1) {
        this.isHelper = true;
      }
      else {
        this.isHelper = false;
      }}
    );
  }
}
