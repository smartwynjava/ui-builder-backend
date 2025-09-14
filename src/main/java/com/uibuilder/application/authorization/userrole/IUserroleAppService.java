package com.uibuilder.application.authorization.userrole;

import java.util.List;
import java.util.Map;

import com.uibuilder.domain.model.QUserroleEntity;
import com.uibuilder.domain.model.RoleEntity;
import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.model.UserroleId;
import com.querydsl.core.BooleanBuilder;
import com.uibuilder.application.authorization.userrole.dto.*;
import com.uibuilder.commons.search.SearchCriteria;
import com.uibuilder.commons.search.SearchFields;

import org.springframework.data.domain.Pageable;

public interface IUserroleAppService {

	public CreateUserroleOutput create(CreateUserroleInput userrole);

    void delete(UserroleId userroleId, Long tenantId);

    public UpdateUserroleOutput update(UserroleId userroleId, UpdateUserroleInput input);

    public FindUserroleByIdOutput findById(UserroleId userroleId);
    
    public FindUserroleByIdOutput findByIdAndTenantId(UserroleId userroleId, Long tenantId);

    public List<FindUserroleByIdOutput> find(SearchCriteria search, Pageable pageable) throws Exception;

    public GetUserOutput getUser(UserroleId userroleId, Long tenantId);
    
    public GetRoleOutput getRole(UserroleId userroleId, Long tenantId);
    
    public boolean checkIfRoleAlreadyAssigned(UserEntity foundUser,RoleEntity foundRole);
    
    public BooleanBuilder search(SearchCriteria search) throws Exception;
    
    public BooleanBuilder searchAllProperties(QUserroleEntity userrole,String value,String operator);
    
    public void checkProperties(List<String> list) throws Exception ;
    
    public BooleanBuilder searchSpecificProperty(QUserroleEntity userrole,List<String> list,String value,String operator);
    
    public BooleanBuilder searchKeyValuePair(QUserroleEntity userrole, Map<String,SearchFields> map,Map<String,String> joinColumns);
    
    public UserroleId parseUserroleKey(String keysString);
}
