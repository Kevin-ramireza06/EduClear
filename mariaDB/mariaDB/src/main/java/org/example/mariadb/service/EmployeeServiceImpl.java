package org.example.mariadb.service;

import org.example.mariadb.model.Employee;
import org.example.mariadb.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    /**este metodo nos da todos los empleados compaginados*/
    @Override
    public Page<Employee> getAll(Pageable pageable){
        return repository.findAll(pageable);
    }

    /**este metodo busca empleado por id y si no existe lanza un error*/
    @Override
    public Employee findById(Integer id){
        return repository.findById(id).orElseThrow(()->new RuntimeException("No encontrado"));
    }

    /**este metodo guarda o actualiza un empleado en la base de datos*/
    @Override
    public Employee save(Employee employee){
        return repository.save(employee);
    }

    @Override
    public void updateEmployees(List<Employee> updates) {
        for (Employee partial : updates) {
            Employee existing = repository.findById(partial.getId())
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado: " + partial.getId()));

            // SOLO estos 3 campos están permitidos
            if (partial.getMailClient() != null)
                existing.setMailClient(partial.getMailClient());

            if (partial.getClientId() != null)
                existing.setClientId(partial.getClientId());

            if (partial.getPhoneNumber() != null)
                existing.setPhoneNumber(partial.getPhoneNumber());

            repository.save(existing);  // genera el UPDATE exacto
        }
    }

    @Override
    public Page<Employee> search(String name, String surname, Pageable pageable) {
        //si el nombre no es nulo ni esta en blanco y a la vez el surname no es nulo ni en blanco hace la busqueda por nombre y apellido
        if (name != null && !name.isBlank() && surname != null && !surname.isBlank()) {
            return repository.findByNameContainingIgnoreCaseAndSurnameContainingIgnoreCase(name, surname, pageable);
        }
        //si el nombre no es nulo ni en blanco hace la busqueda por nombre
        if (name != null && !name.isBlank()) {
            return repository.findByNameContainingIgnoreCase(name, pageable);
        }
        //si el surname no es nulo ni esta en blanco hace la busqueda por surname
        if (surname != null && !surname.isBlank()) {
            return repository.findBySurnameContainingIgnoreCase(surname, pageable);
        }
        // Si no se da ningún filtro → lista completa (controlado por el controller)
        return repository.findAll(pageable);
    }

    /**
     * este metodo elimina un empleado por  su id
     *
     * @return
     */
    @Override
    public boolean deleteById(Integer id){
        if(id==null || id<=0){
            return false;
        }
        if(!repository.existsById(id)){
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
