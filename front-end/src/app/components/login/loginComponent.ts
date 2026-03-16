
import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-login-component',
  standalone: true,
  imports: [],
  templateUrl: './loginComponent.html',
  styleUrl: './loginComponent.scss',
})
export class LoginComponent {
  @Input() title: string = "";
  @Input() primaryBtnText: string = "";
  @Input() secondaryBtnText: string = "";
  @Input() disablePrimaryBtn: boolean = true;
  @Output("submit") onSubmit = new EventEmitter();

  @Output("navigate") onNavigate = new EventEmitter();

  submit() {
    this.onSubmit.emit();
  }

  navigate() {
    this.onNavigate.emit();
  }
}
