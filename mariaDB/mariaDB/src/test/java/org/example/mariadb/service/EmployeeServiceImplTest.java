package org.example.mariadb.service;


import org.example.mariadb.model.Employee;
import org.example.mariadb.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        employee=new Employee();
        employee.setId(1);
        employee.setName("Ariana");
        employee.setSurname("Moscol");
        employee.setMailPlexus("ArianaMoscol@plexus.tech");

    }
    @DisplayName("Test para listar a todos los empleados")
    @Test
    void getAll() {
        Pageable pageable= PageRequest.of(0,5);
        Page<Employee> page=new PageImpl<>(List.of(employee));

        when(employeeRepository.findAll(pageable)).thenReturn(page);
        Page<Employee>result=employeeService.getAll(pageable);
        assertEquals("Ariana",result.getContent().get(0).getName());
        verify(employeeRepository,times(1)).findAll(pageable);
    }

    @DisplayName("Test para dar de alta a un empleado")
    @Test
    void save() {
        when(employeeRepository.save(employee)).thenReturn(employee);
        Employee result=employeeService.save(employee);
        assertNotNull(result);
        assertEquals("Ariana",result.getName());
        verify(employeeRepository,times(1)).save(employee);
    }

    @DisplayName("Test para actualizar un empleado")
    @Test
    void updateEmployees() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        Employee employeeguardado=new Employee();
        employeeguardado.setId(1);
        employeeguardado.setMailClient("ArianaMoscol@gmail.com");
        employeeguardado.setPhoneNumber("123456789");
        employeeguardado.setClientId("X11111");

        employeeService.updateEmployees(List.of(employeeguardado));

        assertThat(employee.getMailPlexus()).isEqualTo("ArianaMoscol@plexus.tech");
        assertThat(employee.getName()).isEqualTo("Ariana");
        assertThat(employee.getSurname()).isEqualTo("Moscol");

        verify(employeeRepository).findById(1);
        verify(employeeRepository).save(employee);

    }
    @DisplayName("Test para obtener un empleado por ID ")
    @Test
    void findByID() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        Employee employeeguardado= employeeService.findById(employee.getId());
        assertThat(employeeguardado).isNotNull();
    }

    @DisplayName("Test para obtener un empleado por nombre y apellido ")
    @Test
    void serchNameSurname() {
        Pageable pageable= PageRequest.of(0,5);

        Page<Employee> page=new PageImpl<>(List.of(employee));
        when(employeeRepository.findByNameContainingIgnoreCaseAndSurnameContainingIgnoreCase("ari","mos",pageable)).thenReturn(page);

        Page<Employee>result=employeeService.search("ari","mos",pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Ariana");

        verify(employeeRepository).findByNameContainingIgnoreCaseAndSurnameContainingIgnoreCase("ari","mos",pageable);
        verifyNoMoreInteractions(employeeRepository);

    }

    @DisplayName("Test para obtener un empleado por nombre ")
    @Test
    void serchName() {
        Pageable pageable= PageRequest.of(0,5);
        Page<Employee> page=new PageImpl<>(List.of(employee));
        when(employeeRepository.findByNameContainingIgnoreCase("ari",pageable)).thenReturn(page);
        Page<Employee>result=employeeService.search("ari",null,pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Ariana");

        verify(employeeRepository,times(1)).findByNameContainingIgnoreCase("ari",pageable);
        verifyNoMoreInteractions(employeeRepository);
    }

    @DisplayName("Test para obtener un empleado por apellido ")
    @Test
    void serchSurname() {
        Pageable pageable= PageRequest.of(0,5);
        Page<Employee> page=new PageImpl<>(List.of(employee));
        when(employeeRepository.findBySurnameContainingIgnoreCase("mos",pageable)).thenReturn(page);
        Page<Employee>result=employeeService.search(null,"mos",pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSurname()).isEqualTo("Moscol");

        verify(employeeRepository,times(1)).findBySurnameContainingIgnoreCase("mos",pageable);
        verifyNoMoreInteractions(employeeRepository);
    }
    @DisplayName("Test para elimitar un empleado por id")
    @Test
    void deleteById() {
        Integer empleadoId=1;
        when(employeeRepository.existsById(empleadoId)).thenReturn(true);
        boolean result=employeeService.deleteById(empleadoId);
        assertTrue(result);
        verify(employeeRepository,times(1)).deleteById(empleadoId);

    }
}