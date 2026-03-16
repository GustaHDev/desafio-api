import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  constructor(private httpClient: HttpClient) {}

  register(name: string, email: string, password: string, endereco: string) {
    return this.httpClient.post("http://localhost:8080/user", { name, email, password, endereco });
  }
}
