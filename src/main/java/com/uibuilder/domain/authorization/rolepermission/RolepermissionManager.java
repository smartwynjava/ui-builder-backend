package com.uibuilder.domain.authorization.rolepermission;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import com.uibuilder.domain.model.RolepermissionEntity;
import com.uibuilder.domain.model.RolepermissionId;
import com.uibuilder.domain.model.PermissionEntity;
import com.uibuilder.domain.model.RoleEntity;

import com.uibuilder.domain.irepository.IRolepermissionRepository;
import com.querydsl.core.types.Predicate;

@Component
public class RolepermissionManager implements IRolepermissionManager {

    @Autowired
    private IRolepermissionRepository  _rolepermissionRepository;

	public RolepermissionEntity create(RolepermissionEntity rolepermission) {

		return _rolepermissionRepository.save(rolepermission);
	}

	public void delete(RolepermissionEntity rolepermission) {

		_rolepermissionRepository.delete(rolepermission);	
	}

	public RolepermissionEntity update(RolepermissionEntity rolepermission) {

		return _rolepermissionRepository.save(rolepermission);
	}

	public RolepermissionEntity findById(RolepermissionId rolepermissionId) {
	
    Optional<RolepermissionEntity> dbRolepermission= _rolepermissionRepository.findById(rolepermissionId);
		if(dbRolepermission.isPresent()) {
			RolepermissionEntity existingRolepermission = dbRolepermission.get();
		    return existingRolepermission;
		} else {
		    return null;
		}
	}

	public RolepermissionEntity findByIdAndTenantId(RolepermissionId rolepermissionId, Long tenantId) {

		return _rolepermissionRepository.findByIdAndTenantId(rolepermissionId.getRoleId(), rolepermissionId.getPermissionId(), tenantId);
	}
	
	public Page<RolepermissionEntity> findAll(Predicate predicate, Pageable pageable) {

		return _rolepermissionRepository.findAll(predicate,pageable);
	}

    //Permission
	public PermissionEntity getPermission(RolepermissionId rolepermissionId, Long tenantId) {
		
		RolepermissionEntity dbRolepermission = _rolepermissionRepository.findByIdAndTenantId(rolepermissionId.getRoleId(), rolepermissionId.getPermissionId(),  tenantId);
		if(dbRolepermission !=null) {
		    return dbRolepermission.getPermission();
		} else {
		    return null;
		}
	}
	
    //Role
	public RoleEntity getRole(RolepermissionId rolepermissionId, Long tenantId) {
		
		RolepermissionEntity dbRolepermission = _rolepermissionRepository.findByIdAndTenantId(rolepermissionId.getRoleId(), rolepermissionId.getPermissionId(),  tenantId);
		if(dbRolepermission !=null) {
			return dbRolepermission.getRole();
		}
		else return null;
		
	}
	
}
