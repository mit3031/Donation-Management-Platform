import { Injectable } from '@angular/core';
import { LogService } from './log.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { catchError, map, tap } from 'rxjs/operators';
import { User } from './login';
import { Observable, of } from 'rxjs';
import { Router } from '@angular/router';

const httpOptions = {
  headers: new HttpHeaders({
    'Content-Type': 'application/json',
    Authorization: 'my-auth-token'
  })
};

@Injectable({
  providedIn: 'root'
})

/**
 * @fileoverview LoginService holds the 
 * UserController http calls for functionality 
 * with the user's login and status capability.
 */
export class LoginService {

  constructor(
    private logService: LogService,
    private http: HttpClient,
    private router: Router
  ) { }

  /** Base url for UserController */
  private loginURL = 'http://localhost:8080/auth/'


  /**
   * login sents a http request to the UserController to 
   * sign them in. If successful, we will store the User object
   * into the current session.
   * @param username the username we will try to login as
   * @returns Observable holding the User object
   */
  login(username: String): Observable<User> {
    return this.http.post<User>(this.loginURL + "login", username)
    .pipe(
      tap(currentuser =>
        {
          this.log(`ran login service sucessfully`);
          this.storeSession(currentuser);
          this.router.navigate(['/dashboard']); 
        }
      ),
      catchError(this.handleError<User>('login'))
    );
  }
  /**
   * method to register a new user.
   * @param username the username we will try to register as 
   * @param role the role of the user, 0 for helper, 1 for admin
   * @returns Observable holding the User object
   */
  register(username: String, role: Number): Observable<User> {
    const requestBody = { username, role: Number(role) };
    console.log("Sending request:", requestBody);
    return this.http.post<User>(`${this.loginURL}register`, { username, role }, { headers: { 'Content-Type': 'application/json' } })
      .pipe(
        tap(currentUser => {
          this.log(`User registered successfully: ${currentUser.username}`);
          this.storeSession(currentUser);
        }),
        catchError(this.handleError<User>('register'))
      );
  }
  

  /**
   * storeSession uses the angular sessionStorage
   * functionality to set the attributes of the user object
   * into the session storage to be accessed anytime
   * throughout the session. 
   * This should be called when we login.
   * @param user User object we are signed in as
   */
  storeSession(user: User): void {
    sessionStorage.setItem("id", user.userID.toString());
    sessionStorage.setItem("username", user.username);
    sessionStorage.setItem("role", user.role.toString());
    sessionStorage.setItem("balance", user.balance.toFixed(2));
    this.log(`session stored`);
  }

  /**
   * removeSession removes the attributes of the
   * user object.
   * This should be called when we logout.
   */
  removeSession(): void {
    sessionStorage.removeItem("id");
    sessionStorage.removeItem("username");
    sessionStorage.removeItem("role");
    sessionStorage.removeItem("balance");
    this.log(`session removed`);
  }

  /**
   * logout calls the proper http request to the UserController
   * then calls removeSession to remove this attributes if successful
   * @returns Observable Boolean holding the status of the operation
   */
  logout(): Observable<Boolean> {
    return this.http.get<Boolean>(this.loginURL + "logout")
    .pipe(
      tap(_ => {
        this.log(`ran logout service`);
        this.removeSession();
      }),
      catchError(this.handleError<Boolean>('logout'))
    );
  }

  /**
   * addBalance takes the balance addition passed from the html to our backend
   * @param userid userid of the helper trying to add to their balance
   * @param balance amount you want to add to your balance, should be positive
   * @returns Observable Boolean holding the result of the operation
   */
  addBalance(userid: number, balance: Number): Observable<Boolean> {
    if (balance.valueOf() <= 0) {
      this.log(`cannot add a balance 0 or less`);
      return of(false); 
    }
    return this.http.post<Boolean>(this.loginURL + "add/" 
      + userid, balance)
    .pipe(
      tap(_ => {
        if (userid)
        this.getBalance(userid); 
      }),
      catchError(this.handleError<Boolean>(`addBalance`))
    );
  }

  /**
   * deductBalance takes the amount to remove to our backend
   * @param userid userid of the helper trying to add to their balance
   * @param balance amount you want to remove from your balance, should be positive
   * @returns Observable Boolean holding the result of the operation
   */
  deductBalance(userid: number, balance: Number): Observable<Boolean> {
    if (balance.valueOf() <= 0) {
      this.log(`cannot add a balance 0 or less`);
      return of(false); 
    }
    return this.http.post<Boolean>(this.loginURL + "deduct/"+ userid, balance)
    .pipe(
      tap(_ => {
        if (userid)
        this.getBalance(userid); 
      }),
      catchError(this.handleError<Boolean>(`deductBalance`))
    );
  }

  /**
   * getUsername calls the session storage to obtain the username
   * @returns Observable String holding the username
   */
  getUsername(): Observable<String> {
    return of(sessionStorage.getItem("username") as String)
  }

  /**
   * getRole calls the session storage to obtain the user's role
   * @returns Observable Number holding the role
   */
  getRole(): Observable<number> {
    return of((sessionStorage.getItem("role") as unknown as number))
  }

  /**
   * getBalance calls the UserController to get the 
   * balance of the current user.
   * @param id the user's id
   * @returns Observable number holding the new balance
   */
  getBalance(id: number): Observable<number> {
    // using pathvariable
    const name = this.loginURL + "balance/" + id;
    return this.http.get<number>(name).pipe(
      tap(balance => {
        this.updateBalance(balance)
      })
    );
  }

  /**
   * updateBalance updates the session storage
   * @param balance the value of our new balance
   */
  updateBalance(balance: number): void {
    sessionStorage.setItem("balance", balance.toFixed(2));
  }

  /**
   * handleError is an internal function that handles http request errors
   * given in the offical angular tutorial
   * @param operation The name of the function that failed
   * @param result an optional value to return is given
   * @returns result parameter if given
   */
  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
  
      console.error(error);
     // this.log(`${operation} failed with message ${error.message}`);
      
      return of(result as T); // empty result to 'let the app keep running'
    }
  }

  /**
   * log is an internal function that calls logService
   * @param message String message to be passed to the log
   */
  private log(message: string) {
   // this.logService.add(`LoginService: ${message}`)
  }
}
