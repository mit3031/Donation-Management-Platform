import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})

/**
 * @fileoverview LogService holds a series
 * of strings. It will hold onto these until the end
 * of the session. Used in the angular tutorial
 */
export class LogService {
  logs: string[] = [];

  /**
   * add adds the message to our log
   * @param message messages typically hold the piece that called it a status
   */
  add(message: string) {
    this.logs.push(message);
  }

  /**
   * clear resets our logs by setting the array to nothing
   */
  clear() {
    this.logs = [];
  }

  constructor() { }
  
}
