package org.example.mariadb.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.example.mariadb.model.Employee;

import java.util.List;

public final class EmployeeDTO {
    private EmployeeDTO() {}

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Request {
        @NotBlank(message = "name – Obligatorio. Longitud máxima de 50 caracteres")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        private String name;

        @NotBlank(message = "Surname – Obligatorio. Longitud máxima de 150 caracteres")
        @Size(max = 150, message = "El surname no puede superar los 150 caracteres")
        private String surname;
        @NotBlank(message = "PlexusMail – Obligatorio. Error de formato de email")
        @Email(message = "PlexusMail – Obligatorio. Error de formato de email")
        @Size(max = 200, message = "El Mail Plexus no puede superar los 200 caracteres")
        @JsonProperty("mailPlexus")
        private String mailPlexus;
        @Size(max = 50, message = "ClientId – Debe ser un alfanumerico entre 0 y 50 caracteres")
        private String clientId;
        @Email(message = "mailClient - Error de formato de email")
        @Size(max = 200, message = "mailClient - Error de formato de email")
        private String mailClient;
        @Pattern(regexp = "^$|^[0-9]{9}$",
                message = "phoneNumber - El numero de telefono solo puede contener caracteres numericos. Debe tener 9 caracteres de longitud")
        private String phoneNumber;
        private String phoneSn;
    }

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder({
            "id",
            "clientId",
            "name",
            "surname",
            "mailPlexus",
            "mailClient",
            "phoneSn",
            "phoneNumber"
    })

    public static class Response {
        private Integer id;
        private String name;
        private String surname;
        private String mailPlexus;
        private String clientId;
        private String mailClient;
        private String phoneNumber;
        private String phoneSn;
    }

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder({
            "employees",
            "totalPages",
            "totalElements"
    })

    public static class ListResponse {
        private List<Response> employees;
        private int totalPages;
        private long totalElements;
    }


    @Getter @Setter
    public static class UpdateRequest {
        private Integer id;
        private String mailClient;
        private String clientId;
        private String phoneNumber;
    }


    @Getter @Setter
    public static class UpdateList {
        private List<Employee> employees;
    }


    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DeleteResponse {
        private List<Integer> deleted;
        private List<Integer> notDeleted;
    }


}
