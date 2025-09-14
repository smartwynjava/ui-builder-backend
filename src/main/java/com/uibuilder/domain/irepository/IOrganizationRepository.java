package com.uibuilder.domain.irepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.uibuilder.domain.model.OrganizationEntity;

public interface IOrganizationRepository extends JpaRepository<OrganizationEntity, Long>, QuerydslPredicateExecutor<OrganizationEntity> {

	OrganizationEntity findByName(String name);
}
