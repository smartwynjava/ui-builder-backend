package com.uibuilder.application.authorization.role;

import org.springframework.data.domain.Pageable;

import com.uibuilder.domain.model.QRoleEntity;
import com.querydsl.core.BooleanBuilder;
import com.uibuilder.application.authorization.role.dto.*;
import com.uibuilder.commons.search.SearchCriteria;
import com.uibuilder.commons.search.SearchFields;

import java.util.List;
import java.util.Map;

public interface IRoleAppService {
    // CRUD Operations

    public CreateRoleOutput create(CreateRoleInput input);

    public void delete(Long rid, Long tenantId);

    public UpdateRoleOutput update(Long roleId, UpdateRoleInput input);

    public FindRoleByIdOutput findById(Long rid);
    
    public FindRoleByIdOutput findByIdAndTenantId(Long rid, Long tenantId);
    
    public FindRoleByNameOutput findByRoleNameAndTenantId(String roleName, Long tenantId);

    public List<FindRoleByIdOutput> find(SearchCriteria search, Pageable pageable) throws Exception;

    public BooleanBuilder search(SearchCriteria search) throws Exception;
    
    public BooleanBuilder searchAllProperties(QRoleEntity role,String value,String operator);
    
    public void checkProperties(List<String> list) throws Exception;
    
    public BooleanBuilder searchSpecificProperty(QRoleEntity role,List<String> list,String value,String operator);
    
    public BooleanBuilder searchKeyValuePair(QRoleEntity role, Map<String,SearchFields> map,Map<String,String> joinColumns);
    
    public Map<String,String> parseRolepermissionJoinColumn(String keysString);
    
    public Map<String,String> parseUserroleJoinColumn(String keysString);
    
}
