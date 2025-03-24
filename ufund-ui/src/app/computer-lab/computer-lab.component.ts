import { Component, OnInit } from '@angular/core';


@Component({
  selector: 'app-computer-lab',
  standalone: false,
  templateUrl: './computer-lab.component.html',
  styleUrl: './computer-lab.component.css'
})
export class ComputerLabComponent implements OnInit {

  // for when no implementation
  message?: string;
  username: string | null = null;
  role?: number;
  edu_subbed?: boolean;
  upkeep_subbed?: boolean;

  ngOnInit(): void {
    this.getSession();
  }

  getSession(): void {
    this.username = sessionStorage.getItem("username");
    this.role = sessionStorage.getItem("role") as unknown as number;
    // check user status of subscription
  }

  education_subscribe(): void {
    this.message="subscribed";
    sessionStorage.setItem("edu", "1");
    this.edu_subbed = true;
    // change user file
  }

  education_unsubscribe(): void {
    // change user file
    sessionStorage.setItem("edu", "0");
    this.edu_subbed = false;
  }

  upkeep_subscribe(): void {
    this.message="subscribed to upkeep";
    sessionStorage.setItem("upkeep", "1");
    // update user file
    this.upkeep_subbed = true;
  }

  upkeep_unsubscibe(): void {
    this.message="unsubscribed from upkeep";
    sessionStorage.setItem("upkeep", "0");
    // update user file
    this.upkeep_subbed = false;
  }
}
