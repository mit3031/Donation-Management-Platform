import { Component, Input } from '@angular/core';
import { Need } from '../need';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { NeedService } from '../need.service';
import { OnInit } from '@angular/core';
import { LoginService } from '../login.service';

@Component({
  selector: 'app-need-details',
  standalone: false,
  templateUrl: './need-details.component.html',
  styleUrl: './need-details.component.css'
})
export class NeedDetailsComponent implements OnInit {

  constructor(
    private route: ActivatedRoute, // route: id
    private needService: NeedService, // need data
    private location: Location,  // browser
    private loginService: LoginService,
  ) {}

  ngOnInit(): void {
    this.getNeed();
    this.getStatus();
  }

  getNeed(): void {
    const name = String(this.route.snapshot.paramMap.get('id'));
    this.needService.getNeed(name).subscribe(need => this.need = need);
  }

  goBack(): void {
    this.location.back();
  }

  getStatus(): void {
    this.loginService.getUser().subscribe(user => this.admin = user.manager);
  }

  @Input() admin?: Boolean;
  @Input() need?: Need;
}
