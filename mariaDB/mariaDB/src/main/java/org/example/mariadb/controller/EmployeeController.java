package org.example.mariadb.controller;

import org.example.mariadb.service.EmployeeService;
import org.example.mariadb.dto.EmployeeDTO;
import org.example.mariadb.mapper.EmployeeMapper;
import org.example.mariadb.model.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("api/employees")
public class EmployeeController {

    private static final String ERROR_MSG =
            "Parámetros mal informados. Los valores mínimos aceptados son size=1 y page=0. No introduzca nada para obtener los valores por defecto";

    private EmployeeService service;
    private final EmployeeMapper mapper;

    @Autowired
    public EmployeeController(EmployeeService service, EmployeeMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }


    @GetMapping
    public ResponseEntity<?> listAll(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size) {

        /* Validación -> 400 / page no  puede ser negativo,size debe ser almenos  1.*/
        if (page < 0 || size < 1) {
            return ResponseEntity.badRequest().body(
                   /*crea un mapa inmutable*/
                    Map.of("message", ERROR_MSG)
            );
        }

        /**protege la logica interna ante errores*/
        try {

            /*representa la paginacion*/
            Pageable pageable = PageRequest.of(page, size);

            /**Llama a la clase de servicio para obtener los datos paginados*/
            Page<Employee> employeesPage = service.getAll(pageable);

            /** Construir respuesta personalizada (con DTO)
             * El DTO ListResponse agrega metadatos de paginacion
             * para que el cliente sepa cuantas paginas y elementos hay*/
            EmployeeDTO.ListResponse response = new EmployeeDTO.ListResponse();
            response.setEmployees(mapper.toResponseList(employeesPage.getContent()));
            response.setTotalPages(employeesPage.getTotalPages());
            response.setTotalElements(employeesPage.getTotalElements());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Se ha producido un error técnico, pruebe de nuevo"));
        }
    }

    /*Modificacion por error en el formato
     * estaba devolviendo una entidad en vez de EmployeeDTO.response
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO.Response> findById(@PathVariable Integer id){
        Employee employee=service.findById(id);
        EmployeeDTO.Response response =mapper.toResponse(employee);
        return ResponseEntity.ok(response);
    }

    //en lugar de search puede ir name?
    @GetMapping("/search")
    public ResponseEntity<EmployeeDTO.ListResponse> getByName(@RequestParam String name, Pageable pageable) {
        Page<Employee> employees = service.getByName(name, pageable);
        EmployeeDTO.ListResponse response = new EmployeeDTO.ListResponse();
        response.setEmployees(mapper.toResponseList(employees.getContent()));
        response.setTotalPages(employees.getTotalPages());
        response.setTotalElements(employees.getTotalElements());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/surname")
    public ResponseEntity<EmployeeDTO.ListResponse> getBySurname(@RequestParam String surname, Pageable pageable) {
        Page<Employee> employees = service.getBySurname(surname, pageable);
        EmployeeDTO.ListResponse response = new EmployeeDTO.ListResponse();
        response.setEmployees(mapper.toResponseList(employees.getContent()));
        response.setTotalPages(employees.getTotalPages());
        response.setTotalElements(employees.getTotalElements());

        return ResponseEntity.ok(response);
    }*/

    @GetMapping("/search")
    public ResponseEntity<EmployeeDTO.ListResponse> search(
            @RequestParam (value = "id",required = false)Integer id,
            @RequestParam (value = "name",required = false)String name,
            @RequestParam (value = "surname",required = false)String surname,
            Pageable pageable){


        // si se mesclan en la busqueda id con otros filtros, devuelve error400
        if (id != null && (name != null || surname != null)) {
            return ResponseEntity.badRequest().build();
        }

        Page<Employee> employees;

        if (id != null) {
            // se le da prioridad al id
            Employee emp = service.findById(id); // lanza excepción o maneja 404
            List<Employee> list = emp != null ? List.of(emp) : List.of();
            employees = new PageImpl<>(list, pageable, list.size());
        } else {
            // permite el filtrado en name o surname o todos juntos
            employees = service.search(name, surname, pageable);
        }

        EmployeeDTO.ListResponse response = new EmployeeDTO.ListResponse();
        response.setEmployees(mapper.toResponseList(employees.getContent()));
        response.setTotalPages(employees.getTotalPages());
        response.setTotalElements(employees.getTotalElements());

        return ResponseEntity.ok(response);
    }
    @PostMapping
    public ResponseEntity<Employee>create(@RequestBody Employee employee){
        Employee saved=service.save(employee);
        return ResponseEntity.ok(saved);
    }

    @PutMapping
    public ResponseEntity<?> updateEmployees(@RequestBody EmployeeDTO.UpdateList request) {
        try {
            service.updateEmployees(request.getEmployees());
            return ResponseEntity.ok(Map.of("message", "Empleados actualizados correctamente"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Se ha producido un error técnico, pruebe de nuevo"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarEmployee(@PathVariable Integer id) {
        if (id == null || id <= 0) {
            return ResponseEntity.badRequest().body("ID inválido.");
        }
        boolean eliminado= service.deleteById(id);
        if (!eliminado) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario con ID " + id + " no encontrado.");
        }
        return ResponseEntity.ok("Employee con ID " + id + " eliminado correctamente.");
    }

}

