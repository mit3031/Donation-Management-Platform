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

  login(username: String): Observable<User> {
    return this.http.post<User>(this.loginURL + "login", {name: username}, httpOptions )
    .pipe(
      tap(_ => this.log(`ran login service`)),
      catchError(this.handleError<User>('login'))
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

  getUser(): Observable<User> {
    return this.http.get<User>(this.loginURL + "check")
    .pipe(
      tap(_ => this.log(`ran getUser`)),
      catchError(this.handleError<User>(`getUser`))
    );
  }
}
