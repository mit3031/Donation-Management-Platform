import { Component, OnInit, Output } from '@angular/core';
import {FormsModule} from '@angular/forms';
import { Need } from '../need';
import { NgFor, NgIf, UpperCasePipe } from '@angular/common';
import { NeedService } from '../need.service';
import { LogService } from '../log.service';
import { LoginService } from '../login.service';
import { User } from '../login';

@Component({
  selector: 'app-need',
  standalone: false,
  templateUrl: './need.component.html',
  styleUrl: './need.component.css'
})
export class NeedComponent implements OnInit {

  needs: Need[] = [];  // Needs is a Need[] type that is empty  

  @Output() role?:Number;  // may be passed to the child

  constructor(
    private needService: NeedService, 
    private logService: LogService, 
    private loginService: LoginService 
  ) {}

  onSelect(need: Need): void {
    this.logService.add(`NeedComponent: Selected need with id:${need.id} and name:${need.name}`);
  }

  ngOnInit(): void {
    this.getNeeds("");
    this.getRole();
  }

  getNeeds(name: String): void {
    this.needService.getNeeds(name).subscribe(needs => this.needs = needs); 
    this.logService.add(`NeedComponent: Subscribed to getNeeds with parameter ` + name);
  }

  getRole(): void {
    this.loginService.getRole().subscribe(role => this.role = role);
    this.logService.add(`NeedComponent: Subscribed to getRole`);
    this.logService.add(`${this.role}`);
  }

  deleteNeed(name: String): void {
    // defensive check for extra help
    if (this.role != 2) {
      return;
    }

    // check if name is given
    name = name.trim();

    // if name does not exist than we cannot delete it
    if (!name) {
      return;
    }

    // attempt to delete
    this.needService.deleteNeed(name).subscribe(result => {this.getNeeds("")});
 
  }



}
