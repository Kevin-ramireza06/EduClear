import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../enviroments/enviroments';
import { Observable } from 'rxjs';
import { Device } from '../../models/device.model';
import { ResponseDevice } from '../../models/responseDevice';

@Injectable({
  providedIn: 'root',
})
export class DeviceService {
  private httpDevice = inject(HttpClient);
  private apiUrl = `${environment.apiDevices}/devices`;

  public getDevices():Observable<ResponseDevice> {
    return this.httpDevice.get<ResponseDevice>(this.apiUrl);
  }

  public getDeviceByAssignedTo(id: number): Observable<ResponseDevice> {
    const url = `${this.apiUrl}/${id}`;
    return this.httpDevice.get<ResponseDevice>(url);
  }

  public getDeviceBysErialNumber(serialNumber: string): Observable<ResponseDevice> {
    const url = `${this.apiUrl}/serialNumber?serialNumber=${serialNumber}`;
    return this.httpDevice.get<ResponseDevice>(url);
  }

}
