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

/**
 * @fileoverview BasketService holds the BasketController calls
 * for functionality with the user's funding basket.
 * This is used by more functions than just the 
 * {@link BasketComponent}. 
 * @author Aidan Mayes Poduslo
 */
export class BasketService {

  constructor(
    private logService: LogService,
    private http: HttpClient,
  ) { }

  /** Base url for BasketController */
  private basketURL = 'http://localhost:8080/basket';

  /**
   * getBasket calls an http request to get the basket from the server
   * @param userId The id of the current user, can be any role
   * @returns Observable basket of the user, can be empty
   */
  getBasket(userId: number): Observable<Basket> {
    // maybe have functionality here to double check user is a helper
    return this.http.get<Basket>(this.basketURL + "/helper/" + userId).pipe(
      tap(_ => this.log(`obtained user basket`)),
      catchError(this.handleError<Basket>(`getBasket`))
    );
  }

  /**
   * getBasketNeeds uses the search method, 
   * passes empty string if no search term
   * @param userId The id of the current user, can be any role
   * @param searchTerm If empty, returns all needs in the basket
   * @returns Observable list of needs in the users basket
   */
  getBasketNeeds(userId: Number, searchTerm: String): Observable<Need[]> {
    return this.http.get<Need[]>
    (`${this.basketURL}/${userId}/searchNeeds?searchTerm=${searchTerm}`).pipe(
      tap(_ => this.log(`obtained basket's needs`)),
      catchError(this.handleError<Need[]>(`getBasketNeeds`))
    );
  }

  /**
   * addNeedtoBasket adds the specific need given
   * @param userid The id of the current user, can be any role
   * @param needId The id of the need we want to add
   * @returns Observable boolean stating if the operation worked
   */
  addNeedToBasket(userid: number, needId: number): Observable<boolean> {
    return this.http.post<boolean>(this.basketURL + "/" + userid, needId).pipe(
      tap(_ => this.log(`added need with id ${needId} to user with id ${userid}'s basket`)),
      catchError(this.handleError<boolean>(`addNeedToBasket`))
    );
  }

  /**
   * getBasketNeedIDs gets the ids of all needs in the user's basket
   * @param userid The id of the current user, can be any role
   * @returns Observable list of needids in the basket
   */
  getBasketNeedIDs(userid: number): Observable<Number[]> {
    return this.http.get<Number[]>(this.basketURL + "/" +
      userid + "/need-ids").pipe(
        tap(_ => this.log(`obtained all id's in basket`)),
        catchError(this.handleError<Number[]>(`getBasketNeedIDs`))
      );
  }

  /**
   * removeNeedFromBasket removes a single need from the current user's basket
   * @param userid The id of the current user, can be any role
   * @param needid The id of the need we want to remove
   * @returns Observable boolean stating if the operation worked
   */
  removeNeedFromBasket(userid: Number, needid: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.basketURL}/${userid}/${needid}`).pipe(
      tap(_ => this.log(`removed need with id ${needid} from basket with userid ${userid}`)),
      catchError(this.handleError<boolean>(`removeNeedFromBasket`))
    );
  }

  /**
   * removeNeedFromBaskets is dangerous. This should only be called
   * when the need is deleted from the cupboard, 
   * as it deletes the need from all baskets!
   * @param needid The id of the need we want to remove
   * @returns Observable boolean stating if the operation worked
   */
  removeNeedFromBaskets(needid: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.basketURL}/${needid}`).pipe(
      tap(_ => this.log(`removed need with id ${needid} from all baskets`)),
      catchError(this.handleError<boolean>(`removeNeedFromBaskets`))
    );
  }

  /**
   * purchaseNeedinBasket takes the need selected and passes its attributes
   * to the controller. As this is a post operation, we need to have a body,
   * however, our controller function uses a parameter instead, so we just
   * pass the quantity there. In reality, it does nothing.
   * @param userid The user's id
   * @param needid The id of the need
   * @param quantity The amount of the need we want to purchase
   * @returns Observable String describing the outcome of the operation
   */
  purchaseNeedinBasket(userid: number, needid: number, quantity: number): Observable<String> {
    return this.http.post<String>(`${this.basketURL}/${userid}/purchase/${needid}`, quantity)
    .pipe(
      tap(_ => {this.log(`cool`)}),
      catchError(this.handleError<String>(`purchaseNeedinBasket`))
    );
  }

  
  getPurchaseHistory(userid: number): Observable<String[]> {
    return this.http.get<String[]>(`${this.basketURL}/${userid}/purchase-history`).pipe(
      tap(_ => this.log(`purchase history gotten`)),
      catchError(this.handleError<String[]>(`getPurchaseHistory`))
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
    this.logService.add(`BasketService: ${message}`)
  }
}
