import { Injectable } from '@angular/core';
import { Need } from './need';
import { NEEDS } from './mock_needs';
import { Observable, of } from 'rxjs';
import { LogService } from './log.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { catchError, map, tap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})

export class NeedService {

  constructor(
    private logService: LogService,
    private http: HttpClient ) {}

  private cupboardURL = 'http://localhost:8080/needs';

  getNeeds(name: String): Observable<Need[]> {
    return this.http.get<Need[]>(this.cupboardURL + "/?name=" + name)
    .pipe(
      tap(_ => this.log('obtained need list')),
      catchError(this.handleError<Need[]>('getNeeds', []))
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

  getNeed(name: String): Observable<Need> {
    const URL = this.cupboardURL + '/' + name;
    console.log(URL)
    return this.http.get<Need>(URL).pipe(
      tap(_ => this.log(`obtained need with name=${name}`)),
      catchError(this.handleError<Need>(`getNeed name:${name}`))
    );
  }

  deleteNeed(name: String): Observable<Boolean> {
    return this.http.delete<Boolean>(`${this.cupboardURL}/?name=${name}`).pipe(
      tap(_ => this.log(`Need with name=${name} has been deleted`)),
      catchError(this.handleError<Boolean>(`deleteNeed name:${name}`))
    );
  }
}
