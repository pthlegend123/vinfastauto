package com.graduation.project.ecommerce.vinfastauto.mappers;

import com.graduation.project.ecommerce.vinfastauto.dtos.MaintenanceBookingDto;
import com.graduation.project.ecommerce.vinfastauto.entities.MaintenanceBooking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MaintenanceBookingMapper extends BaseMapper<MaintenanceBooking, MaintenanceBookingDto> {

    @Override
    @Mapping(source = "customer.customerCode", target = "customerCode")
    @Mapping(source = "customer.fullName", target = "customerName")
    @Mapping(source = "technician.employeeCode", target = "technicianCode")
    @Mapping(source = "technician.fullName", target = "technicianName")
    MaintenanceBookingDto toDto(MaintenanceBooking booking);

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "technician", ignore = true)
    MaintenanceBooking toEntity(MaintenanceBookingDto dto);

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "technician", ignore = true)
    void updateEntityFromDto(MaintenanceBookingDto dto, @MappingTarget MaintenanceBooking booking);
}
