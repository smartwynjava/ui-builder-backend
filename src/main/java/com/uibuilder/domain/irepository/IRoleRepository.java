package com.uibuilder.domain.irepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import com.uibuilder.domain.model.RoleEntity;

@Repository
public interface IRoleRepository extends JpaRepository<RoleEntity, Long>, QuerydslPredicateExecutor<RoleEntity> {

	@Query("select u from RoleEntity u where u.name = ?1 and u.organization.id= ?2")
	RoleEntity findByRoleNameAndTenantId(String value, Long tenantId);
	
	@Query("select u from RoleEntity u where u.id = ?1 and u.organization.id= ?2")
	RoleEntity findByIdAndTenantId(Long id, Long tenantId);
}