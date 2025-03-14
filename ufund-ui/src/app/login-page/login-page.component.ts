import { Component, Input } from '@angular/core';
import { LoginService } from '../login.service';
import { LogService } from '../log.service';
import { User } from '../login';
import { OnInit } from '@angular/core';
import { NgForm } from '@angular/forms';

@Component({
  selector: 'app-login-page',
  standalone: false,
  templateUrl: './login-page.component.html',
  styleUrl: './login-page.component.css'
})
export class LoginPageComponent implements OnInit {


  canLogin?: boolean = false;

  constructor(
    private loginService: LoginService,
    private logService: LogService,
  ) {}
  
  ngOnInit(): void {   
    this.getUser()
    this.loginCheck();
  }

  getUser(): void {
    this.loginService.getUsername().subscribe(user => this.username = user);
    this.logService.add(`Login-PageComponent: Subscribed to getUser`);
  }

  printUsername(): void {
    this.logService.add(`${this.username}`);
  }

  loginCheck(): void {
    this.printUsername();
    if (this.username === undefined) {
      this.enableLogin();
    }
    else {
      this.disableLogin();
    }
  }

  enableLogin(): void {
    this.canLogin=true; 
  }

  disableLogin(): void {
    this.canLogin=false;
  }

  login(name: String): void {
    this.loginService.login(name)
      .subscribe(result => {
        this.logService.add(`Login-PageCompoent: Logged in? ${result}`); 
      });
    this.logService.add(`Login-PageComponent: Attempted to Login`);
    this.loginCheck();
  }

  @Input() username?: String;

}
