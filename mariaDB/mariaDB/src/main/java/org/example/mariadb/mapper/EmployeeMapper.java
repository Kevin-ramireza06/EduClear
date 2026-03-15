package org.example.mariadb.mapper;

import org.example.mariadb.dto.EmployeeDTO;
import org.example.mariadb.model.Employee;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    EmployeeDTO.Response toResponse(Employee entity);
    List<EmployeeDTO.Response> toResponseList(List<Employee> entities);
}
