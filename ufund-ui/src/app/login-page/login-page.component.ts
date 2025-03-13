import { Component } from '@angular/core';
import { LoginService } from '../login.service';
import { LogService } from '../log.service';
import { User } from '../login';
import { OnInit } from '@angular/core';

@Component({
  selector: 'app-login-page',
  standalone: false,
  templateUrl: './login-page.component.html',
  styleUrl: './login-page.component.css'
})
export class LoginPageComponent implements OnInit {
  
 // username?: String;

  currentUser?: User;

  constructor(
    private loginService: LoginService,
    private logService: LogService,
  ) {}
  
  ngOnInit(): void {   
    this.getUser();
  }

  getUser(): void {
    this.loginService.getUser().subscribe(user => this.currentUser = user);
    this.logService.add(`Login-PageComponent: Subscribed to getUser`);
  }

  login(name: String): void {
    this.loginService.login(name).subscribe(user => this.currentUser = user);
    this.logService.add(`Login-PageComponent: Attempted to Login`);
  }
}
