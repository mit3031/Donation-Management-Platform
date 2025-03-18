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

/**
 * @fileoverview NeedDetailsComponent holds the
 * view of an individual need.
 * @author Aidan Mayes Poduslo
 */
export class NeedDetailsComponent implements OnInit {

  constructor(
    private route: ActivatedRoute, // route: id
    private needService: NeedService, // need data
    private location: Location,  // browser
    private loginService: LoginService,
  ) {}

  ngOnInit(): void {
    this.getNeed();
    this.getRole();
  }

  /**
   * getNeed takes our need's name from the url and passes it
   * to our needService to get the need object it represents
   */
  getNeed(): void {
    const name = String(this.route.snapshot.paramMap.get('id'));
    this.needService.getNeed(name).subscribe(need => this.need = need);
  }

  /**
   * goBack runs the call to return to our previous page when
   * viewing a need. This could be the cupboard or the basket.
   */
  goBack(): void {
    this.location.back();
  }

  /**
   * getRole subscribes to the loginService to get the user's role
   */
  getRole(): void {
    this.loginService.getRole().subscribe(role => this.admin = role);
  }

  /**
   * saveUpdate is called when a manager updates a need.
   * We check if the need exists (the html writes to our need attribute)
   * and update it if our need service. On a successful call, we return to
   * the cupboard view.
   */
  saveUpdate(): void {
    if (this.need) {
      this.needService.updateNeed(this.need).subscribe(_ => this.goBack());
    }
  }

  @Input() admin?: Number;
  @Input() need?: Need;
}
