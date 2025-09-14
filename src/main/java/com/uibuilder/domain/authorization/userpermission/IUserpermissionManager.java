package com.uibuilder.domain.authorization.userpermission;

import com.querydsl.core.types.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.uibuilder.domain.model.UserpermissionEntity;
import com.uibuilder.domain.model.UserpermissionId;
import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.model.PermissionEntity;

public interface IUserpermissionManager {
    // CRUD Operations
    public UserpermissionEntity create(UserpermissionEntity userpermission);

    void delete(UserpermissionEntity userpermission);

    public UserpermissionEntity update(UserpermissionEntity userpermission);

    public UserpermissionEntity findById(UserpermissionId userpermissionId);
    
    public UserpermissionEntity findByIdAndTenantId(UserpermissionId userpermissionId, Long tenantId);

    public Page<UserpermissionEntity> findAll(Predicate predicate, Pageable pageable);
   
    //User
    public UserEntity getUser(UserpermissionId userpermissionId, Long tenantId);
  
    //Permission
    public PermissionEntity getPermission(UserpermissionId userpermissionId, Long tenantId);
  
}
