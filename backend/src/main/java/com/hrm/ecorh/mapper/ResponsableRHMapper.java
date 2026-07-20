package com.hrm.ecorh.mapper;


import org.mapstruct.*;

import com.hrm.ecorh.dto.request.CreateResponsableRHRequest;
import com.hrm.ecorh.dto.response.AuditLogResponse;
import com.hrm.ecorh.dto.response.ResponsableRHResponse;
import com.hrm.ecorh.entities.AuditLog;
import com.hrm.ecorh.entities.ResponsableRH;

/**
 * MapStruct mapper pour ResponsableRH et AuditLog.
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ResponsableRHMapper {

    /**
     * Convertit un ResponsableRH en ResponsableRHResponse.
     */
    @Mapping(target = "role", expression = "java(rh.getRole().name())")
    ResponsableRHResponse toResponse(ResponsableRH rh);

    /**
     * Crée un ResponsableRH à partir d'une requête de création.
     */
    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "password",  ignore = true)
    @Mapping(target = "role",      expression = "java(com.hrm.ecorh.entities.Role.RESPONSABLE_RH)")
    @Mapping(target = "isActive",  constant = "true")
    @Mapping(target = "connecte",  constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    ResponsableRH toEntity(CreateResponsableRHRequest request);

    /**
     * Convertit un AuditLog en AuditLogResponse.
     */
    @Mapping(target = "action", expression = "java(log.getAction().name())")
    AuditLogResponse toAuditResponse(AuditLog log);
}
