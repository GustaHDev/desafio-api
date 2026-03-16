import { Component } from '@angular/core';
import { HomeComponent } from '../../components/home/homeComponent';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    HomeComponent
  ],
  templateUrl: './home.html',
  styleUrls: ['./home.css'],
})
export class Home {

}
