package com.uibuilder.domain.irepository;

import com.uibuilder.domain.model.UserpermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.model.UserpermissionEntity;

@Repository
public interface IUserpermissionRepository extends JpaRepository<UserpermissionEntity, UserpermissionId>,QuerydslPredicateExecutor<UserpermissionEntity> {
   
	 @Query("select u from UserpermissionEntity u where u.userId = ?1 and u.permissionId = ?2 and u.organization.id = ?3")
	 UserpermissionEntity findByIdAndTenantId(Long userId, Long permissionId, Long tenantId);
}
