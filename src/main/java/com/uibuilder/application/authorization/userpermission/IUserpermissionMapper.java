package com.uibuilder.application.authorization.userpermission;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.model.PermissionEntity;
import com.uibuilder.domain.model.UserpermissionEntity;
import com.uibuilder.application.authorization.userpermission.dto.*;


@Mapper(componentModel = "spring")
public interface IUserpermissionMapper {

	UserpermissionEntity createUserpermissionInputToUserpermissionEntity(CreateUserpermissionInput userpermissionDto);

	@Mappings({ 
		@Mapping(source = "user.userName", target = "userDescriptiveField"),                   
		@Mapping(source = "user.id", target = "userId"),  
		@Mapping(source = "permission.name", target = "permissionDescriptiveField"),                   
		@Mapping(source = "permission.id", target = "permissionId")                   
	}) 
	CreateUserpermissionOutput userAndPermissionEntityToCreateUserpermissionOutput(UserEntity user, PermissionEntity permission);

	UserpermissionEntity updateUserpermissionInputToUserpermissionEntity(UpdateUserpermissionInput userpermissionDto);

	@Mappings({ 
		@Mapping(source = "user.userName", target = "userDescriptiveField"),                   
		@Mapping(source = "user.id", target = "userId"),  
		@Mapping(source = "permission.name", target = "permissionDescriptiveField"),                   
		@Mapping(source = "permission.id", target = "permissionId")                  
	}) 
	UpdateUserpermissionOutput userpermissionEntityToUpdateUserpermissionOutput(UserpermissionEntity entity);

	@Mappings({ 
		@Mapping(source = "user.userName", target = "userDescriptiveField"),                   
		@Mapping(source = "user.id", target = "userId"),  
		@Mapping(source = "permission.name", target = "permissionDescriptiveField"),                   
		@Mapping(source = "permission.id", target = "permissionId")                  
	}) 
	FindUserpermissionByIdOutput userpermissionEntityToFindUserpermissionByIdOutput(UserpermissionEntity entity);

	@Mappings({
		@Mapping(source = "userpermission.permissionId", target = "userpermissionPermissionId"),
		@Mapping(source = "userpermission.userId", target = "userpermissionUserId")
	})
	GetUserOutput userEntityToGetUserOutput(UserEntity user, UserpermissionEntity userpermission);


	@Mappings({
		@Mapping(source = "userpermission.userId", target = "userpermissionUserId"),
		@Mapping(source = "userpermission.permissionId", target = "userpermissionPermissionId"),
		@Mapping(source = "permission.id", target = "id")
	})
	GetPermissionOutput permissionEntityToGetPermissionOutput(PermissionEntity permission, UserpermissionEntity userpermission);

}
