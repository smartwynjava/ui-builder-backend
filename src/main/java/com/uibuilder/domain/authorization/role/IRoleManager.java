package com.uibuilder.domain.authorization.role;

import com.uibuilder.domain.model.RoleEntity;
import com.querydsl.core.types.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRoleManager {

    // CRUD Operations
    public RoleEntity create(RoleEntity role);

    public void delete(RoleEntity role);

    public RoleEntity update(RoleEntity role);

    public RoleEntity findById(Long roleId);
    
    public RoleEntity findByIdAndTenantId(Long roleId, Long tenantId);

    public RoleEntity findByRoleNameAndTenantId(String roleName, Long tenantId);
    
    public Page<RoleEntity> findAll(Predicate predicate, Pageable pageable);

}

