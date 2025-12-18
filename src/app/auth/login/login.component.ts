import { Component } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { HttpClient, provideHttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  standalone: true,
  selector: 'app-login',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.component.html'
})
export class LoginComponent {

  loginForm = this.fb.group({
    username: ['', Validators.required],
    password: ['', Validators.required]
  });

  error = '';

  constructor(
    private fb: FormBuilder,
    // private http: HttpClient,
    private router: Router
  ) {}

  submit() {
    // if (this.loginForm.invalid) return;

    // this.http.post<any>('http://localhost:8080/auth/login', this.loginForm.value)
    //   .subscribe({
    //     next: res => {
    //       sessionStorage.setItem('accessToken', res.accessToken);
    //       this.router.navigate(['/dashboard']);
    //     },
    //     error: () => {
    //       this.error = 'Invalid username or password';
    //     }
    //   });
  }
}
