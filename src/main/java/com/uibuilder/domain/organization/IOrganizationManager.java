package com.uibuilder.domain.organization;

import com.querydsl.core.types.Predicate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.uibuilder.domain.model.OrganizationEntity;

public interface IOrganizationManager {
   
    public OrganizationEntity create(OrganizationEntity organization);

    public void delete(OrganizationEntity organization);

    public OrganizationEntity update(OrganizationEntity organization);

    public OrganizationEntity findById(Long id);
    
    public OrganizationEntity findByName(String name);
	
    public Page<OrganizationEntity> findAll(Predicate predicate, Pageable pageable);
    
}
