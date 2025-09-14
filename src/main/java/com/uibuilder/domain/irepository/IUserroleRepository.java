package com.uibuilder.domain.irepository;

import com.uibuilder.domain.model.UserroleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import com.uibuilder.domain.model.UserroleEntity;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserroleRepository extends JpaRepository<UserroleEntity, UserroleId>,QuerydslPredicateExecutor<UserroleEntity> {

	@Query("select e from UserroleEntity e where e.userId = ?1 and e.roleId = ?2 and e.organization.id = ?3")
	UserroleEntity findByIdAndTenantId(Long userId, Long roleId, Long tenantId);

}
