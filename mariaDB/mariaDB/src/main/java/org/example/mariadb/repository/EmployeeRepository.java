package org.example.mariadb.repository;


import org.example.mariadb.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**nos permite usar la interfaz en el services*/
@Repository
public interface EmployeeRepository extends JpaRepository<Employee,Integer> {//el extends crea un repositorio que nos permitira usar funciones sin escribir nada

    Page<Employee> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Employee> findBySurnameContainingIgnoreCase(String surname, Pageable pageable);

    Page<Employee> findByNameContainingIgnoreCaseAndSurnameContainingIgnoreCase(
            String name,
            String surname,
            Pageable pageable
    );

}
