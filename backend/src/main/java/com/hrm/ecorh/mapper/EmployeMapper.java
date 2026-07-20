package com.hrm.ecorh.mapper;


import org.mapstruct.*;

import com.hrm.ecorh.dto.request.CreateEmployeRequest;
import com.hrm.ecorh.dto.request.UpdateEmployeRequest;
import com.hrm.ecorh.dto.response.EmployeResponse;
import com.hrm.ecorh.entities.Employe;
/**
 * MapStruct mapper pour la conversion entre Employe et ses DTOs.
 * Le composant Spring est injecté automatiquement grâce à
 * -Amapstruct.defaultComponentModel=spring dans le pom.xml.
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface EmployeMapper {

    /**
     * Convertit un Employe en EmployeResponse.
     * Le champ photo est mappé vers photoUrl.
     */
    @Mapping(target = "role",     expression = "java(employe.getRole().name())")
    @Mapping(target = "photoUrl", source = "photo")
    EmployeResponse toResponse(Employe employe);

    /**
     * Crée un Employe à partir d'une requête de création.
     * Les champs gérés ailleurs (id, password, role, audit) sont ignorés.
     */
    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "password",  ignore = true)
    @Mapping(target = "role",      expression = "java(com.hrm.ecorh.entities.Role.EMPLOYE)")
    @Mapping(target = "isActive",  constant = "true")
    @Mapping(target = "connecte",  constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "photo",     ignore = true)
    Employe toEntity(CreateEmployeRequest request);

    /**
     * Met à jour un Employe existant avec les champs non-nuls du DTO.
     * NullValuePropertyMappingStrategy.IGNORE préserve les valeurs existantes.
     */
    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "password",  ignore = true)
    @Mapping(target = "matricule", ignore = true)
    @Mapping(target = "role",      ignore = true)
    @Mapping(target = "isActive",  ignore = true)
    @Mapping(target = "connecte",  ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "photo",     ignore = true)
    void updateFromRequest(UpdateEmployeRequest request, @MappingTarget Employe employe);
}
