package com.uibuilder.domain.authorization.role;

import java.util.Optional;
import com.uibuilder.domain.model.RoleEntity;
import com.uibuilder.domain.irepository.IRoleRepository;
import com.querydsl.core.types.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class RoleManager implements IRoleManager {

    @Autowired
    private IRoleRepository  _roleRepository;
    
	public RoleEntity create(RoleEntity role) {

		return _roleRepository.save(role);
	}

	public void delete(RoleEntity role) {

		_roleRepository.delete(role);	
	}

	public RoleEntity update(RoleEntity role) {

		return _roleRepository.save(role);
	}
	
	// Internal Operations
	public RoleEntity findByRoleNameAndTenantId(String roleName, Long tenantId) {
		return _roleRepository.findByRoleNameAndTenantId(roleName, tenantId);
	}
	
	// Internal Operations
	public RoleEntity findByIdAndTenantId(Long roleId, Long tenantId) {
		return _roleRepository.findByIdAndTenantId(roleId, tenantId);
	}

	public RoleEntity findById(Long roleId)
    {
    Optional<RoleEntity> dbRole= _roleRepository.findById(roleId);
		if(dbRole.isPresent()) {
			RoleEntity existingRole = dbRole.get();
		    return existingRole;
		} else {
		    return null;
		}
	}

	public Page<RoleEntity> findAll(Predicate predicate, Pageable pageable) {

		return _roleRepository.findAll(predicate,pageable);
	}

}
