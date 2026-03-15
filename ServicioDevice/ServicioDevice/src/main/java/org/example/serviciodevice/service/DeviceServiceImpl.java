package org.example.serviciodevice.service;

import jakarta.transaction.Transactional;
import org.example.serviciodevice.dto.DeviceDTO;
import org.example.serviciodevice.model.Device;
import org.example.serviciodevice.repository.DeviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.example.serviciodevice.dto.DeviceDTO.DeleteResult;
import org.example.serviciodevice.dto.DeviceDTO.UpdateAssigned;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeviceServiceImpl implements DeviceService{

    @Autowired
    private DeviceRepository repository;

    public DeviceServiceImpl(DeviceRepository repository){
        this.repository=repository;
    }

    @Override
    public Page<Device> getAll(Pageable pageable) {
        try{
            return repository.findAll(pageable);
        }catch(DataAccessException e){
            throw new RuntimeException("Se ha producido un error tecnico, pruebe de nuevo",e);
        }
    }

    @Override
    public Optional<Device> findByAssignedTo(Integer assigned) {
        if(assigned == null){
            throw new IllegalArgumentException("El id del empleado asignado debe ser un valor numerico");
        }
        try {
            // No encontrado → devolvemos lista vacía, que el controller convertirá en 404
            return repository.findByAssignedTo(assigned);
        }catch(DataAccessException e){
            throw new RuntimeException("Se ha producido un error técnico, pruebe de nuevo",e);
        }
    }

    @Override
    public Optional<Device> findBySerialNumber(String serialNumber) {
        if(serialNumber == null || !serialNumber.matches("^[A-Za-z0-9]{11}$")){
            throw new IllegalArgumentException("El número de serie debe ser un alfanumérico de longitud 11");
        }
        try {

            return repository.findBySerialNumber(serialNumber);
        }catch(DataAccessException e){
            throw new RuntimeException("Se ha producido un error técnico, pruebe de nuevo",e);
        }
    }

    @Override
    public List<String> saveDevice(List<Device> save) {
        List<String> failed = new ArrayList<>();
        for (Device d : save) {
            boolean validSerial = d.getSerialNumber() != null &&
                    d.getSerialNumber().matches("^[A-Za-z0-9]{11}$");
            boolean validOS = d.getOperatingSystem() != null &&
                    d.getOperatingSystem().matches("^[A-Za-z0-9]{3,50}$");
            if (validSerial && validOS) {
                try {
                    repository.save(d);
                } catch (Exception e) {
                    failed.add(d.getSerialNumber());
                }
            } else {
                failed.add(d.getSerialNumber() != null ? d.getSerialNumber() : "(null-serial)");
            }
        }
        return failed;
    }


    @Override
    public List<String> updateAssignedToBySerialNumber(List<UpdateAssigned> items) {
        List<String> failed = new ArrayList<>();
        for (UpdateAssigned item : items) {
            String serial = item.getSerialNumber();
            // Validación requerida por el ejercicio
            if (serial == null || !serial.matches("^[A-Za-z0-9]{11}$")) {
                if (serial != null) {
                    failed.add(serial);
                }
                continue;
            }
            try {
                int updated = repository.updateAssignedToBySerialNumber(
                        item.getAssignedTo(),
                        serial
                );
                if (updated == 0) {
                    failed.add(serial);
                }
            } catch (DataAccessException e) {
                failed.add(serial);
            }
        }
        return failed;
    }


    @Override
    public DeleteResult deleteBySerialNumbers(List<String> serialNumber) {
        List<String> deleted = new ArrayList<>();
        List<String> notDeleted = new ArrayList<>();
        for (String serial : serialNumber) {
            try {
                long deleteCount = repository.deleteBySerialNumber(serial);
                if (deleteCount == 1) {
                    deleted.add(serial); // Eliminado con éxito
                } else {
                    notDeleted.add(serial); // No existía o no se pudo borrar
                }
            } catch (Exception e) {
                // Cualquier error → lo metemos en notDeleted
                notDeleted.add(serial);
            }
        }
        return new DeleteResult(deleted, notDeleted);
    }

}
