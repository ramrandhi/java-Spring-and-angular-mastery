import { Component } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { HttpClient, provideHttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  standalone: true,
  selector: 'app-register',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './register.component.html'
})
export class RegisterComponent {

  registerForm = this.fb.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required]
  });

  error = '';

  constructor(
    private fb: FormBuilder,
    // private http: HttpClient,
    private router: Router
  ) {}

  submit() {
    // if (this.registerForm.invalid) return;

    // this.http.post('http://localhost:8080/auth/register', this.registerForm.value)
    //   .subscribe({
    //     next: () => this.router.navigate(['/login']),
    //     error: () => this.error = 'Registration failed'
    //   });
  }
}
