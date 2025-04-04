import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { NeedComponent } from './need/need.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { NeedDetailsComponent } from './need-details/need-details.component';
import { LoginPageComponent } from './login-page/login-page.component';
import { BasketComponent } from './funding-basket/basket/basket.component';
import { ComputerLabComponent } from './computer-lab/computer-lab.component';
import { ProfileComponent } from './profile/profile.component';

const routes: Routes = [
  { path: 'cupboard', component: NeedComponent },
  { path: 'dashboard', component: DashboardComponent },
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'cupboard/:id', component: NeedDetailsComponent },
  { path: 'login', component: LoginPageComponent },
  { path: 'basket', component: BasketComponent },
  { path: 'lab', component: ComputerLabComponent },
  { path: 'profile' , component: ProfileComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
