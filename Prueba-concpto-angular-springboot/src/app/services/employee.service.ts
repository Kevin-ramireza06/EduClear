import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../enviroments/enviroments';
import { Observable } from 'rxjs';
import { Employee } from '../../models/employee.model';
import { ResponseEmployees } from '../../models/responseEmployees';

@Injectable({
  providedIn: 'root',
})
export class EmployeeService {
  private httpDevice = inject(HttpClient);
  private apiUrl = `${environment.apiEmployees}/employees`;

  public getEmployees():Observable<ResponseEmployees> {
    return this.httpDevice.get<ResponseEmployees>(this.apiUrl);
  }

  public getEmployeeById(id: number): Observable<ResponseEmployees> {
    const url = `${this.apiUrl}/${id}`;
    return this.httpDevice.get<ResponseEmployees>(url);
  }

  public createEmployee(employee: Employee): Observable<ResponseEmployees> {
    return this.httpDevice.post<ResponseEmployees>(this.apiUrl, employee);
  }

  public updateEmployee(id: number, employee: Employee): Observable<ResponseEmployees> {
    const url = `${this.apiUrl}/${id}`;
    return this.httpDevice.put<ResponseEmployees>(url, employee);
  }

  public deleteEmployee(id: number): Observable<any> {
    const url = `${this.apiUrl}/${id}`;
    return this.httpDevice.delete(url, { responseType: 'text' });
  }
}
