package com.uibuilder.application.authorization.permission;

import com.uibuilder.domain.model.PermissionEntity;
import com.uibuilder.application.authorization.permission.dto.*;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IPermissionMapper {
     PermissionEntity createPermissionInputToPermissionEntity(CreatePermissionInput permissionDto);
   
     CreatePermissionOutput permissionEntityToCreatePermissionOutput(PermissionEntity entity);

     PermissionEntity updatePermissionInputToPermissionEntity(UpdatePermissionInput permissionDto);

     UpdatePermissionOutput permissionEntityToUpdatePermissionOutput(PermissionEntity entity);

     FindPermissionByIdOutput permissionEntityToFindPermissionByIdOutput(PermissionEntity entity);

     FindPermissionByNameOutput permissionEntityToFindPermissionByNameOutput(PermissionEntity entity);
   
}