import { Component, OnInit } from '@angular/core';
import { LogService } from '../log.service';
import { LoginService } from '../login.service';


@Component({
  selector: 'app-computer-lab',
  standalone: false,
  templateUrl: './computer-lab.component.html',
  styleUrl: './computer-lab.component.css'
})
export class ComputerLabComponent implements OnInit {

  // for when no implementation
  message?: string;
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

  getSession(): void {
    this.id = sessionStorage.getItem("id") as unknown as number;
    this.username = sessionStorage.getItem("username");
    this.role = sessionStorage.getItem("role") as unknown as number;
    this.edu_subbed = sessionStorage.getItem("education");
    this.upkeep_subbed = sessionStorage.getItem("upkeep");
  }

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
