import { Injectable } from '@angular/core';
import { Need } from './need';
import { NEEDS } from './mock_needs';
import { Observable, of } from 'rxjs';
import { LogService } from './log.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { catchError, map, skip, tap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})

/**
 * @fileoverview NeedService is focused on the
 * interaction with the NeedController and handles all its interactions.
 * @author Aidan Mayes Poduslo
 */
export class NeedService {

  constructor(
    private logService: LogService,
    private http: HttpClient 
  ) {}

  /** Base url for NeedController */
  private cupboardURL = 'http://localhost:8080/needs';

  /**
   * getNeeds takes our search term passed in and
   * calls its respective NeedController function
   * @param name search term
   * @returns Observable containing our Need objects
   */
  getNeeds(name: String): Observable<Need[]> {
    return this.http.get<Need[]>(this.cupboardURL + "/?name=" + name)
    .pipe(
      tap(_ => this.log('obtained need list')),
      catchError(this.handleError<Need[]>('getNeeds', []))
    );
  }

  /**
   * handleError is an internal function that handles http request errors
   * @param operation The name of the function that failed
   * @param result an optional value to return is given
   * @returns result parameter if given
   */
  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {

      console.error(error);
      this.log(`${operation} failed with message ${error.message}`);
    
      return of(result as T); // empty result to 'let the app keep running'
    }
  }

  /**
   * log is an internal function that calls logService
   * @param message String message to be passed to the log
   */
  private log(message: string) {
    this.logService.add(`NeedService: ${message}`)
  }

  /**
   * getNeed takes our need's name and 
   * calls its respective NeedController function
   * @param name name of the need
   * @returns Observable containing our single Need
   */
  getNeed(name: String): Observable<Need> {
    const URL = this.cupboardURL + '/' + name;
    console.log(URL)
    return this.http.get<Need>(URL).pipe(
      tap(_ => this.log(`obtained need with name=${name}`)),
      catchError(this.handleError<Need>(`getNeed name:${name}`))
    );
  }

  /**
   * addNeed takes our Need object and adds it to our
   * cupboard using a http call.
   * @param need Need object to be added
   * @returns Observable containing our added Need
   */
  addNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(this.cupboardURL, need).pipe(
      tap(_ => this.log(`added need with name=${need.name}`)),
      catchError(this.handleError<Need>(`addNeed name:${need.name}`)))
  };
  
  /**
   * updateNeed takes our Need object and tries to update
   * an old need with its same id using the NeedController
   * @param need Updated need object
   * @returns Observable containing our updated Need
   */
  updateNeed(need: Need): Observable<Need> {
    return this.http.put<Need>(this.cupboardURL, need).pipe(
      // displays id since the name of the need can change in an update
      tap(_ => this.log(`Updated need with id=${need.needID}`)),
      catchError(this.handleError<Need>(`updateNeed ${need}`))
    );
  }

  /**
   * deleteNeed takes our need's name and attempted to delete it
   * from the cupboard.
   * @param name name of the need to be deleted
   * @returns Observable boolean with the status of the operation
   */
  deleteNeed(name: String): Observable<Boolean> {
    return this.http.delete<Boolean>(`${this.cupboardURL}/?name=${name}`).pipe(
      tap(_ => this.log(`Need with name=${name} has been deleted`)),
      catchError(this.handleError<Boolean>(`deleteNeed name:${name}`))
    );
  }
}
