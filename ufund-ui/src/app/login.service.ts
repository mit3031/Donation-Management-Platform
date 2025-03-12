import { Injectable } from '@angular/core';
import { LogService } from './log.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { catchError, map, tap } from 'rxjs/operators';
import { Login } from './login';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LoginService {

  constructor(
    private logService: LogService,
    private http: HttpClient
  ) { }

  private loginURL = 'http://localhost:8080/auth/'

  login(username: String): Observable<Login> {
    return this.http.post<Login>(this.loginURL + "login", {name: username})
    .pipe(
      tap(_ => this.log(`ran login service`)),
      catchError(this.handleError<Login>('login'))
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
    this.logService.add(`NeedService: ${message}`)
  }

  getUser(): Observable<Login> {
    return this.http.get<Login>(this.loginURL + "check")
    .pipe(
      tap(_ => this.log(`ran getUser`)),
      catchError(this.handleError<Login>(`getUser`))
    );
  }
}
