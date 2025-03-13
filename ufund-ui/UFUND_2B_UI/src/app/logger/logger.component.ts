import { Component } from '@angular/core';
import { LogService } from '../log.service';

@Component({
  selector: 'app-logger',
  standalone: false,
  templateUrl: './logger.component.html',
  styleUrl: './logger.component.css'
})
export class LoggerComponent {

  // inject logger into component
  // use component HTML to display log output
  constructor(public logService: LogService) {}
}
