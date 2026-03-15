import { Component, inject, signal } from '@angular/core';
import { DeviceService } from '../../services/device.service';
import { Device } from '../../../models/device.model';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-devices',
  imports: [ReactiveFormsModule],
  templateUrl: './devices.html',
  styleUrl: './devices.css',
})
export class DevicesComponent {
  private _httpDevice = inject(DeviceService);

  public devices = signal<Device[]>([]);
  private fb = inject(FormBuilder);


  deleteForm = this.fb.group({
    id: ['', Validators.required]
  });

  asignedForm = this.fb.group({
    id: ['', Validators.required]
  });

  ngOnInit(): void {
    this.loadDevices();
  }

  private loadDevices(): void {
    this._httpDevice.getDevices().subscribe({
      next: (data) => {
        this.devices.set(data.devices);
        console.log(data);
        
      },
      error: (error) => {
        console.error('Error obteniendo dispositivos:', error);
      },
    })   
  }

  obtenerDispositivoPorNumeroDeSerie(){
    if (this.asignedForm.valid) {
      const id = this.asignedForm.value.id;
      
      this._httpDevice.getDeviceBysErialNumber(id!).subscribe({
        next: (data) => {
          console.log(data);
        },
        error: (err) => console.error('Error al obtener el dispositivo:', err)
      });
    }
  }

  obtenerDispositivoPorNumeroDeAsignacion(){
    if (this.asignedForm.valid) {
      const id = this.asignedForm.value.id;
      
      this._httpDevice.getDeviceByAssignedTo(Number(id)).subscribe({
        next: (data) => {
          console.log(data);
        },
        error: (err) => console.error('Error al obtener el dispositivo:', err)
      });
    }
  }
}
