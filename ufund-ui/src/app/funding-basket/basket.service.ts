import { Injectable } from '@angular/core';
import { Basket } from './basket';
import { Need } from '../need';
import { LogService } from '../log.service';
import { HttpClient } from '@angular/common/http';
import { catchError, map, tap } from 'rxjs/operators';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BasketService {

  constructor(
    private logService: LogService,
    private http: HttpClient,
  ) { }

  

  private basketURL = 'http://localhost:8080/basket';

  getBasket(userId: number): Observable<Basket> {
    // maybe have functionality here to double check user is a helper
    return this.http.get<Basket>(this.basketURL + "/helper/" + userId).pipe(
      tap(_ => this.log(`obtained user basket`)),
      catchError(this.handleError<Basket>(`getBasket`))
    );
  }

  // uses the search method, passes empty string if no search term
  getBasketNeeds(userId: Number, searchTerm: String): Observable<Need[]> {
    return this.http.get<Need[]>
    (`${this.basketURL}/${userId}/searchNeeds?searchTerm=${searchTerm}`).pipe(
      tap(_ => this.log(`obtained basket's needs`)),
      catchError(this.handleError<Need[]>(`getBasketNeeds`))
    );
  }

  addNeedToBasket(userid: number, needId: number): Observable<boolean> {
    return this.http.post<boolean>(this.basketURL + "/" + userid, needId).pipe(
      tap(_ => this.log(`added need with id ${needId} to user with id ${userid}'s basket`)),
      catchError(this.handleError<boolean>(`addNeedToBasket`))
    );
  }

  getBasketNeedIDs(userid: number): Observable<Number[]> {
    return this.http.get<Number[]>(this.basketURL + "/" +
      userid + "/need-ids").pipe(
        tap(_ => this.log(`obtained all id's in basket`)),
        catchError(this.handleError<Number[]>(`getBasketNeedIDs`))
      );
  }

  removeNeedFromBasket(userid: Number, needid: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.basketURL}/${userid}/${needid}`).pipe(
      tap(_ => this.log(`removed need with id ${needid} from basket with userid ${userid}`)),
      catchError(this.handleError<boolean>(`removeNeedFromBasket`))
    );
  }

  removeNeedFromBaskets(needid: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.basketURL}/${needid}`).pipe(
      tap(_ => this.log(`removed need with id ${needid} from all baskets`)),
      catchError(this.handleError<boolean>(`removeNeedFromBaskets`))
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
    this.logService.add(`BasketService: ${message}`)
  }
}
