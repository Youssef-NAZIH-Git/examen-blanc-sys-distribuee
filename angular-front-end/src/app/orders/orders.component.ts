import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Component({
  selector: 'app-orders',
  imports: [CommonModule, FormsModule],
  templateUrl: './orders.component.html'
})
export class OrdersComponent implements OnInit {
  host = environment.backendHost + "/ORDER-SERVICE";
  // statuts possibles apres le statut actuel
  nextStatuses : any = {
    CREATED: ["ACTIVATED", "ABANDONED"],
    ACTIVATED: ["IN_PREPARATION", "ABANDONED"],
    IN_PREPARATION: ["SHIPPED"],
    SHIPPED: ["DELIVERED"]
  };
  orders : any;
  customers : any = [];
  products : any = [];
  details : any;
  orderForm : any = {};
  lineForm : any = { quantity: 1, discount: 0 };
  errorMessage = "";

  constructor(private http: HttpClient) { }

  ngOnInit() {
    this.loadOrders();
    this.http.get(environment.backendHost + "/CUSTOMER-SERVICE/query/customer/all")
      .subscribe({
        next : data => { this.customers = data; },
        error : err => { console.log(err); }
      })
    this.http.get(environment.backendHost + "/INVENTORY-SERVICE/query/product/all")
      .subscribe({
        next : data => { this.products = data; },
        error : err => { console.log(err); }
      })
  }

  loadOrders() {
    this.http.get(this.host + "/query/order/all")
      .subscribe({
        next : data => { this.orders = data; },
        error : err => { console.log(err); }
      })
  }

  showDetails(orderId: string) {
    this.http.get(this.host + "/query/order/" + orderId)
      .subscribe({
        next : data => { this.details = data; },
        error : err => { console.log(err); }
      })
  }

  customerName(customerId: string) {
    return this.customers.find((c: any) => c.id == customerId)?.name;
  }

  createOrder() {
    this.send("post", "/commands/order/create", this.orderForm, () => this.orderForm = {});
  }

  // le prix unitaire vient du produit choisi
  selectProduct() {
    this.lineForm.unitPrice = this.products.find((p: any) => p.id == this.lineForm.productId)?.price;
  }

  addLine() {
    this.lineForm.orderId = this.details.order.id;
    this.send("post", "/commands/order/addLine", this.lineForm,
      () => this.lineForm = { quantity: 1, discount: 0 });
  }

  updateStatus(status: string) {
    this.send("put", "/commands/order/updateStatus", { orderId: this.details.order.id, status: status });
  }

  private send(method: string, url: string, body: any, done: () => void = () => {}) {
    this.errorMessage = "";
    this.http.request(method, this.host + url, { body: body, responseType: 'text' })
      .subscribe({
        next : () => {
          done();
          // la partie query est mise a jour apres l'evenement
          setTimeout(() => {
            this.loadOrders();
            if (this.details) this.showDetails(this.details.order.id);
          }, 500);
        },
        error : err => { this.errorMessage = err.error; }
      })
  }
}
