import { Component } from '@angular/core';
import { LoginComponent } from '../../components/login/loginComponent';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { email } from '@angular/forms/signals';
import { PrimaryInput } from '../../components/primary-input/primary-input';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth/auth-service';
import { ToastrService } from 'ngx-toastr';

interface loginForm {
  email: FormControl,
  password: FormControl
}

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    LoginComponent,
    PrimaryInput,
    ReactiveFormsModule
  ],
  providers: [
    AuthService
  ],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login {
  loginForm!: FormGroup<loginForm>;

  constructor(
    private router: Router,
    private authService: AuthService,
    private toastrService: ToastrService
  ) {
    this.loginForm = new FormGroup({
      email: new FormControl('', [Validators.required, Validators.email]),
      password: new FormControl('', [Validators.required, Validators.minLength(6)]),
    })
  }

  submit() {
    this.authService.login(this.loginForm.value.email, this.loginForm.value.password).subscribe({
      next: () => this.toastrService.success("Login realizado com sucesso"),
      error: () => this.toastrService.error("Erro ao realizar login")
    })
  }

  navigate() {
    this.router.navigate(["register"]);
  }
}
