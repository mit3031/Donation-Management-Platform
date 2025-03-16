import { Injectable } from '@angular/core';
import { LogService } from './log.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { catchError, map, tap } from 'rxjs/operators';
import { User } from './login';
import { Observable, of } from 'rxjs';

const httpOptions = {
  headers: new HttpHeaders({
    'Content-Type': 'application/json',
    Authorization: 'my-auth-token'
  })
};

@Injectable({
  providedIn: 'root'
})

export class LoginService {

  constructor(
    private logService: LogService,
    private http: HttpClient,
  ) { }

  private loginURL = 'http://localhost:8080/auth/'

  username?: string;

  login(username: String): Observable<User> {
    return this.http.post<User>(this.loginURL + "login", username)
    .pipe(
      tap(currentuser =>
        {
          this.log(`ran login service sucessfully`);
          this.storeSession(currentuser);
        }
      ),
      catchError(this.handleError<User>('login'))
    );
  }

  storeSession(user: User): void {
    sessionStorage.setItem("id", user.userId.toString());
    sessionStorage.setItem("username", user.username);
    sessionStorage.setItem("role", user.role.toString());
    this.log(`session stored`);
  }

  removeSession(): void {
    sessionStorage.removeItem("id");
    sessionStorage.removeItem("username");
    sessionStorage.removeItem("role");
    this.log(`session removed`);
  }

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

  
  getUsername(): Observable<String> {
    return of(sessionStorage.getItem("username") as String)
  }

  getRole(): Observable<Number> {
    return of((sessionStorage.getItem("role") as unknown as Number))
  }
    

  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
  
      console.error(error);
      this.log(`${operation} failed with message ${error.message}`);
      
      return of(result as T); // empty result to 'let the app keep running'
    }
  }
  
  private log(message: string) {
    this.logService.add(`LoginService: ${message}`)
  }
}
