package com.uibuilder.domain.irepository;

import com.uibuilder.domain.model.RolepermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import com.uibuilder.domain.model.RolepermissionEntity;
import org.springframework.stereotype.Repository;

@Repository
public interface IRolepermissionRepository extends JpaRepository<RolepermissionEntity, RolepermissionId>,QuerydslPredicateExecutor<RolepermissionEntity> {

	   @Query("select u from RolepermissionEntity u where u.roleId = ?1 and u.permissionId = ?2 and u.organization.id = ?3")
	   RolepermissionEntity findByIdAndTenantId(Long roleId, Long permissionId, Long tenantId);
}
