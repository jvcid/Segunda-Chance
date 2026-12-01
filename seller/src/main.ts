import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { SellerApp } from './app/app';
import { routes } from './app/app.routes';
bootstrapApplication(SellerApp, {providers:[provideRouter(routes, withComponentInputBinding()),provideHttpClient()]})
  .catch(error => console.error(error));
