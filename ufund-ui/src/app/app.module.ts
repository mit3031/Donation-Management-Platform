import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { NeedComponent } from './need/need.component';
import { NeedDetailsComponent } from './need-details/need-details.component';
import { LoggerComponent } from './logger/logger.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { HttpClientModule } from '@angular/common/http';
import { LoginPageComponent } from './login-page/login-page.component';
import { FundingBasketModule } from './funding-basket/funding-basket.module';
import { BasketComponent } from './funding-basket/basket/basket.component';
import { ProfileComponent } from './profile/profile.component';
import { ComputerLabComponent } from './computer-lab/computer-lab.component';

@NgModule({
  declarations: [
    AppComponent,
    NeedComponent,
    NeedDetailsComponent,
    LoggerComponent,
    DashboardComponent,
    LoginPageComponent,
    ProfileComponent,
    ComputerLabComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    HttpClientModule,
    FundingBasketModule
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
