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

/**
 * @fileoverview LoginPageComponent holds the view of the login page.
 * When the user is not logged in, a login button is displayed 
 * with a field to enter a username.
 * When the user is logged in, a logout button is instead shown.
 * @author Aidan Mayes Poduslo
 */
export class LoginPageComponent implements OnInit {

  /** Boolean that switches the login/logout html code */
  canLogin?: boolean = false;

  constructor(
    private loginService: LoginService,
    private logService: LogService,
  ) {}
  
  ngOnInit(): void {   
    this.getUser()
    this.loginCheck();
  }

  /**
   * getUser subscribes to the loginService to get the user's name
   */
  getUser(): void {
    this.loginService.getUsername().subscribe(user => this.username = user);
   // this.logService.add(`Login-PageComponent: Subscribed to getUser`);
  }

  /**
   * getRole subscribes to the loginService to get the user's role
   */
  getRole(): void {
    this.loginService.getRole().subscribe(role => this.role = role);
  //  this.logService.add(`Login-PageComponent: Subscribed to getRole`);
  }

  /**
   * printUsername adds the username to the log service in case of debugging
   */
  printUsername(): void {
    this.logService.add(`${this.username}`);
  }

  /**
   * loginCheck is called after a login/logout operation to change the status 
   * of the @canLogin? boolean that is checked by the html
   */
  loginCheck(): void {
    if (this.username === undefined || this.username == null ) {
      this.enableLogin();
    }
    else {
      this.disableLogin();
    }
  }

  /**
   * enableLogin enables the login features: the name input and login button
   */
  enableLogin(): void {
    this.canLogin=true; 
  }

  /**
   * disableLogin disables the login features: the name input and login button
   */
  disableLogin(): void {
    this.canLogin=false;
  }

  /**
   * login calls the loginService function to deal with the controller call
   * then calls the functions to refresh the view components
   * @param name username given in the input (html)
   */
  login(name: String): void {
    this.loginService.login(name)
      .subscribe(result => {  
        if (result) {
          this.logService.add(`Logged in!`);
        }
        else {
          this.logService.add(`Failed to Login`);
        }
        this.getUser();
        this.getRole();
        this.loginCheck();
      });
      
  }

  /**
  * register takes the user information and passes
  * it to the loginService to create a new user. 
  * @param name username given in the input 
  * @param role role given in the input 
  */
  register(name: String, role: String): void {
    this.loginService.register(name, <Number><unknown>role)
      .subscribe(result => {  
        if (result) {
          this.logService.add(`User ` + name + ` registered!`);
        }
        else {
          this.logService.add(`Failed to Register`);
        }
        
      });
  }

  /**
   * logout calls the loginService function to logout then
   * calls the functions to refresh the view components
   */
  logout(): void {
    this.loginService.logout().subscribe(result => {
      if (result) {
        this.logService.add(`Logged out!`);
      }
      else {
        this.logService.add(`Failed to Logout`);
      }
      this.getUser();
      this.getRole();
      this.loginCheck();
    });
  }

  // the input tag is not used at this stage
  // maybe in Sprint 3 ill look into this
  @Input() username?: String;
  @Input() role?: Number;
}
