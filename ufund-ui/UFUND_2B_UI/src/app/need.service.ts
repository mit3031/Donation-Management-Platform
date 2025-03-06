import { Injectable } from '@angular/core';
import { Need } from './need';
import { NEEDS } from './mock_needs';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root'
})

export class NeedService {
  constructor() {}

  getNeeds(): Observable<Need[]> {
    const needs = of(NEEDS);
    return needs; // will be connected to backend here, allows independence
  }
}
