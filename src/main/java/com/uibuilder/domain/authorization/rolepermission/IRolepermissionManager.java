package com.uibuilder.domain.authorization.rolepermission;

import com.querydsl.core.types.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.uibuilder.domain.model.RolepermissionEntity;
import com.uibuilder.domain.model.RolepermissionId;
import com.uibuilder.domain.model.PermissionEntity;
import com.uibuilder.domain.model.RoleEntity;

public interface IRolepermissionManager {
    
    public RolepermissionEntity create(RolepermissionEntity rolepermission);

    public void delete(RolepermissionEntity rolepermission);

    public RolepermissionEntity update(RolepermissionEntity rolepermission);

    public RolepermissionEntity findById(RolepermissionId rolepermissionId);
    
    public RolepermissionEntity findByIdAndTenantId(RolepermissionId rolepermissionId, Long tennatId);

    public Page<RolepermissionEntity> findAll(Predicate predicate, Pageable pageable);
   
    //Permission
    public PermissionEntity getPermission(RolepermissionId rolepermissionId, Long tenantId);
  
    //Role
    public RoleEntity getRole(RolepermissionId rolepermissionId, Long tenantId);
  
}
