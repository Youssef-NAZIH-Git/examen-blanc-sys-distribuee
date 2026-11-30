import { Routes } from '@angular/router';
import { AnalyticsComponent } from './analytics/analytics.component';
import { CustomersComponent } from './customers/customers.component';
import { OrdersComponent } from './orders/orders.component';
import { ProductsComponent } from './products/products.component';

export const routes: Routes = [
  { path : "customers", component : CustomersComponent },
  { path : "products", component : ProductsComponent },
  { path : "orders", component : OrdersComponent },
  { path : "analytics", component : AnalyticsComponent },
  { path : "", redirectTo : "customers", pathMatch : "full" }
];
