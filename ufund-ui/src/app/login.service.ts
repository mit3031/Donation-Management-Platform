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
    private http: HttpClient
  ) { }

  private loginURL = 'http://localhost:8080/auth/'

  login(username: String): Observable<Boolean> {
    return this.http.post<Boolean>(this.loginURL + "login", username)
    .pipe(
      tap(_ => this.log(`ran login service`)),
      catchError(this.handleError<Boolean>('login'))
    );
  }

  logout(): Observable<Boolean> {
    return this.http.get<Boolean>(this.loginURL + "logout")
    .pipe(
      tap(_ => this.log(`ran logout service`)),
      catchError(this.handleError<Boolean>('logout'))
    );
  }

  getUsername(): Observable<String> {
    return this.http.get<String>(this.loginURL + "username")
    .pipe(
      tap(_ => this.log(`ran getUsername`)),
      catchError(this.handleError<String>(`getUsername`))
    );
  }

  getRole(): Observable<Number> {
    return this.http.get<Number>(this.loginURL + "role")
    .pipe(
      tap(_ => this.log(`ran getRole`)),
      catchError(this.handleError<Number>(`getRole`))
    );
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
