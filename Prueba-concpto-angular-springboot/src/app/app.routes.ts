import { Routes } from '@angular/router';
import { DevicesComponent } from './pages/devices/devices';
import { EmployeesComponent } from './pages/employees/employees';

export const routes: Routes = [
    { path: '', redirectTo: 'employees', pathMatch: 'full' },
    { path: 'devices', component: DevicesComponent },
    { path: 'employees', component: EmployeesComponent }
];
