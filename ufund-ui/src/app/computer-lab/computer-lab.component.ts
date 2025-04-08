import { Component, OnInit } from '@angular/core';
import { LogService } from '../log.service';
import { LoginService } from '../login.service';


@Component({
  selector: 'app-computer-lab',
  standalone: false,
  templateUrl: './computer-lab.component.html',
  styleUrl: './computer-lab.component.css'
})

/**
 * @fileoverview ComputerLabComponent holds the view of the
 * Computer Lab page. This page is part of our 2nd 10% feature.
 * The manager and the logged out user see only the information
 * about the computer lab. The Helper can see buttons to
 * subscribe themselves to funding the Receiver's education
 * and funding the lab upkeep. 
 */
export class ComputerLabComponent implements OnInit {

  /** Holds the Helper's attributes */
  id?: number 
  username: string | null = null;
  role?: number;
  edu_subbed?: string | null = null;
  upkeep_subbed: string | null = null;

  constructor(
    private logService: LogService,
    private loginService: LoginService
  ) {}

  ngOnInit(): void {
    this.getSession();
  }

  /**
   * getSession takes the attributes of the user from the session storage.
   */
  getSession(): void {
    this.id = sessionStorage.getItem("id") as unknown as number;
    this.username = sessionStorage.getItem("username");
    this.role = sessionStorage.getItem("role") as unknown as number;
    this.edu_subbed = sessionStorage.getItem("education");
    this.upkeep_subbed = sessionStorage.getItem("upkeep");
  }

  /**
   * education_subscribe is called when
   * the hmtl button is hit on the user view. This then
   * calls the loginService to make the user subscribe to education.
   * The loginService call adjusts the backend session, while
   * on a success we change the frontend information.
   * On failure we do not update the frontend. 
   */
  education_subscribe(): void {
    if (this.id) {
      this.loginService.subscribeEducation(this.id).subscribe(edu => {
        if (edu == true) {
          this.logService.add(`Subscribed to Education!`);
          sessionStorage.setItem("education", "true");
          this.edu_subbed = "true";
        }
        else {
          this.logService.add(`Subscribe to Education Failed!`);
          this.edu_subbed = "false"
        }
      });
    }
  }

  /**
   * education_unsubcribe is called when the html button
   * to unsubscribe is hit by the Helper. This calls a loginService
   * function that adjusts the Helper's data on the backend.
   * We then update the data on the frontend view. 
   * On failure we do not update the frontend. 
   */
  education_unsubscribe(): void {
    if (this.id) {
      this.loginService.unsubscribeEducation(this.id).subscribe(edu => {
        if (edu == true) {
          this.logService.add(`Unsubscribed to Education!`);
          sessionStorage.setItem("education", "false");
          this.edu_subbed = "false";
        }
        else {
          this.logService.add(`Unsubscribe from Education Failed!`);
          this.edu_subbed = "true";
        }
      });
    }    
  }

   /**
   * upkeep_subscribe is called when
   * the hmtl button is hit on the user view. This then
   * calls the loginService to make the user subscribe to the upkeep.
   * The loginService call adjusts the backend session, while
   * on a success we change the frontend information.
   * On failure we do not update the frontend. 
   */
  upkeep_subscribe(): void {
    if (this.id) {
      this.loginService.subscribeUpkeep(this.id).subscribe(upkeep => {
        if (upkeep == true) {
          this.logService.add(`Subscribed to Upkeep!`);
          sessionStorage.setItem("upkeep", "true");
          this.upkeep_subbed = "true";
        }
        else {
          this.logService.add(`Subscribe to Upkeep Failed!`);
          this.upkeep_subbed = "false";
        }
      });
    }
  }
 
  /**
   * upkeep_unsubcribe is called when the html button
   * to unsubscribe is hit by the Helper. This calls a loginService
   * function that adjusts the Helper's data on the backend.
   * We then update the data on the frontend view. 
   * On failure we do not update the frontend. 
   */
  upkeep_unsubscibe(): void {
    if (this.id) {
      this.loginService.unsubscribeUpkeep(this.id).subscribe(upkeep => {
        if (upkeep == true) {
          this.upkeep_subbed = "false";
          sessionStorage.setItem("upkeep", "false");
          this.logService.add(`Unsubscribed from Upkeep!`);
        }
        else {
          this.logService.add(`Unsubscribe from Upkeep Failed!`);
          this.upkeep_subbed = "true";
        }
      });
    }
  }
}
