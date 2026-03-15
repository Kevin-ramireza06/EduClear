package org.example.mariadb.controller;



import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.mariadb.model.Employee;
import org.example.mariadb.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private EmployeeService employeeService;


    private Employee employee;

    @BeforeEach
    void setUp() {
        employee=new Employee();
        employee.setId(1);
        employee.setName("Ariana");
        employee.setSurname("Moscol");
        employee.setMailPlexus("ArianaMoscol@plexus.tech");

    }

    @Test
    void listAll() {

    }

    @Test
    void search() {

    }

    @Test
    void create() throws Exception {
        when(employeeService.save(any(Employee.class))).thenReturn(employee);
        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is(employee.getName())))
                .andExpect(jsonPath("$.surname", is(employee.getSurname())))
                .andExpect(jsonPath("$.mailPlexus", is(employee.getMailPlexus())));

    }

    @Test
    void updateEmployees() throws Exception {
        Integer employeId=1;
        Employee employeeGuardado=new Employee();
        employeeGuardado.setMailClient("ArianaMoscol@gmail.com");
        employeeGuardado.setPhoneNumber("123456789");
        employeeGuardado.setClientId("X11111");

        Employee employeeActualizado=new Employee();
        employeeGuardado.setMailClient("ArianaMoscol@gmail.com");
        employeeGuardado.setPhoneNumber("123456789");
        employeeGuardado.setClientId("X11111");

        when(employeeService.findById(employeId)).thenReturn(employeeGuardado);
        when(employeeService.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(put("/employees/{id}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeActualizado)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name",is(employeeActualizado.getName())))
                .andExpect(jsonPath("$.surname",is(employeeActualizado.getSurname())))
                .andExpect(jsonPath("$.mailPlexus",is(employeeActualizado.getMailPlexus())));
    }

    @Test
    void eliminarEmployee() {

    }
}