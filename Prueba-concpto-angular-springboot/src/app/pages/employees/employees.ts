import { Component, inject, OnInit, signal } from '@angular/core';
import { Employee } from '../../../models/employee.model';
import { EmployeeService } from '../../services/employee.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-employees',
  imports: [ReactiveFormsModule],
  templateUrl: './employees.html',
  styleUrl: './employees.css',
})
export class EmployeesComponent implements OnInit {

  private _httpDevice = inject(EmployeeService);

  public allEmployees = signal<Employee[]>([]);
  private fb = inject(FormBuilder);

  employeeForm: FormGroup = this.fb.group({
  name: ['', Validators.required],
  surname: ['', Validators.required],
  mailPlexus: ['', [Validators.required, Validators.email]], 
  mailClient: ['', Validators.email],                        
  clientId: [''],                                            
  phoneNumber: [''],                                         
  phoneSn: ['']                                              
});

deleteForm = this.fb.group({
    id: ['', Validators.required]
  });

  ngOnInit(): void {
    this.loadEmployees();
  }

  private loadEmployees(): void {
    this._httpDevice.getEmployees().subscribe({
      next: (data) => {
        this.allEmployees.set(data.employees);
      },
      error: (error) => {
        console.error('Error fetching employees:', error);
      },
    })  
  }

  createEmployee() {
    if (this.employeeForm.valid) {
      const newEmployee = this.employeeForm.value;
      
      this._httpDevice.createEmployee(newEmployee).subscribe({
        next: (response) => {
          console.log('Empleado creado con éxito:', response);
          this.loadEmployees(); 
          this.employeeForm.reset(); 
        },
        error: (error) => {
          console.error('Error al craer el emplpeado', error);
        },
      });
      
      
    } else {
      console.warn('El formulario tiene errores o está incompleto.');
      this.employeeForm.markAllAsTouched(); 
    }
  }

  borrarEmpleado() {
    if (this.deleteForm.valid) {
      const id = this.deleteForm.value.id;
      
      this._httpDevice.deleteEmployee(Number(id)).subscribe({
        next: () => {
          console.log(`Empleado con ID ${id} borrado exitosamente`);
          this.deleteForm.reset();
          this.loadEmployees(); 

        },
        error: (err) => console.error('Error al borrar:', err)
      });
    }
  }
  

}

