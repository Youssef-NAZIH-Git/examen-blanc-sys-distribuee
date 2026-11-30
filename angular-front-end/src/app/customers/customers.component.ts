import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Component({
  selector: 'app-customers',
  imports: [CommonModule, FormsModule],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  host = environment.backendHost + "/CUSTOMER-SERVICE";
  customers : any;
  form : any = {};
  errorMessage = "";

  constructor(private http: HttpClient) { }

  ngOnInit() {
    this.loadCustomers();
  }

  loadCustomers() {
    this.http.get(this.host + "/query/customer/all")
      .subscribe({
        next : data => { this.customers = data; },
        error : err => { console.log(err); }
      })
  }

  editCustomer(c: any) {
    this.form = { customerId: c.id, name: c.name, address: c.address, email: c.email, phone: c.phone };
  }

  saveCustomer() {
    this.errorMessage = "";
    const request = this.form.customerId
      ? this.http.put(this.host + "/commands/customer/update", this.form, { responseType: 'text' })
      : this.http.post(this.host + "/commands/customer/add", this.form, { responseType: 'text' });
    request.subscribe({
      next : () => {
        this.form = {};
        // la partie query est mise a jour apres l'evenement
        setTimeout(() => this.loadCustomers(), 500);
      },
      error : err => { this.errorMessage = err.status == 403 ? 'ADMIN role required' : err.error; }
    })
  }
}
