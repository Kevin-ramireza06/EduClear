package org.example.mariadb.service;

import org.example.mariadb.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {

    Page<Employee> getAll(Pageable pageable);

    Employee findById(Integer id);

    /**Page<Employee> getByName(String name, Pageable pageable);
    Page<Employee> getBySurname(String surname, Pageable pageable);*/

    Employee save(Employee employee);

    void updateEmployees(List<Employee> updates);

    boolean deleteById(Integer id);

    Page<Employee> search(String name, String surname, Pageable pageable);


}
