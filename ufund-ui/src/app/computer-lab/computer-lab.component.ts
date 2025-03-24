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

  id?: number;

  ngOnInit(): void {

  }


  education_subscribe(): void {

  }

  upkeep_subscribe(): void {

  }
}
