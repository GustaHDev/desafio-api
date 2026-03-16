import { Component } from '@angular/core';
import { RegisterComponent } from '../../components/register/registerComponent';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth/auth-service';
import { ToastrService } from 'ngx-toastr';
import { PrimaryInput } from '../../components/primary-input/primary-input';
import { UserService } from '../../services/user/user-service';

interface SignupForm {
  name: FormControl,
  email: FormControl,
  password: FormControl,
  endereco: FormControl
}

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
    RegisterComponent,
    PrimaryInput,
    ReactiveFormsModule
  ],
  templateUrl: './register.html',
  styleUrl: './register.scss',
})
export class Register {

    signupForm!: FormGroup<SignupForm>;

  constructor(
    private router: Router,
    private userService: UserService,
    private toastrService: ToastrService
  ) {
    this.signupForm = new FormGroup({
      name: new FormControl('', [Validators.required, Validators.minLength(2)]),
      email: new FormControl('', [Validators.required, Validators.email]),
      password: new FormControl('', [Validators.required, Validators.minLength(6)]),
      endereco: new FormControl('', [Validators.required]),
    })
  }

  submit() {
    this.userService.register(this.signupForm.value.name, 
                              this.signupForm.value.email, 
                              this.signupForm.value.password, 
                              this.signupForm.value.endereco)
                      .subscribe({
      next: () => this.toastrService.success("Conta criada com sucesso"),
      error: () => this.toastrService.error("Erro ao criar conta")
    })
  }

  navigate() {
    this.router.navigate(["login"]);
  }

}
