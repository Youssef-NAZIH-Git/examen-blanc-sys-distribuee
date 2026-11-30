import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Component({
  selector: 'app-products',
  imports: [CommonModule, FormsModule],
  templateUrl: './products.component.html'
})
export class ProductsComponent implements OnInit {
  host = environment.backendHost + "/INVENTORY-SERVICE";
  statuses = ["AVAILABLE", "OUT_OF_STOCK", "PRODUCTION", "ABANDONED"];
  products : any;
  categories : any;
  productForm : any = {};
  categoryForm : any = {};
  errorMessage = "";

  constructor(private http: HttpClient) { }

  ngOnInit() {
    this.loadData();
  }

  loadData() {
    this.http.get(this.host + "/query/product/all")
      .subscribe({
        next : data => { this.products = data; },
        error : err => { console.log(err); }
      })
    this.http.get(this.host + "/query/category/all")
      .subscribe({
        next : data => { this.categories = data; },
        error : err => { console.log(err); }
      })
  }

  addCategory() {
    this.send("post", "/commands/category/add", this.categoryForm, () => this.categoryForm = {});
  }

  addProduct() {
    this.send("post", "/commands/product/add", this.productForm, () => this.productForm = {});
  }

  updateStock(p: any, quantity: string) {
    this.send("put", "/commands/product/updateStock", { productId: p.id, quantity: quantity });
  }

  updateStatus(p: any, status: string) {
    this.send("put", "/commands/product/updateStatus", { productId: p.id, status: status });
  }

  private send(method: string, url: string, body: any, done: () => void = () => {}) {
    this.errorMessage = "";
    this.http.request(method, this.host + url, { body: body, responseType: 'text' })
      .subscribe({
        next : () => {
          done();
          // la partie query est mise a jour apres l'evenement
          setTimeout(() => this.loadData(), 500);
        },
        error : err => {
          this.errorMessage = err.status == 403 ? 'ADMIN role required' : err.error;
          this.loadData();
        }
      })
  }
}
