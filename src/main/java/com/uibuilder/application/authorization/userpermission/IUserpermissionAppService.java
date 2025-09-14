package com.uibuilder.application.authorization.userpermission;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;

import com.uibuilder.domain.model.PermissionEntity;
import com.uibuilder.domain.model.QUserpermissionEntity;
import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.model.UserpermissionId;
import com.querydsl.core.BooleanBuilder;
import com.uibuilder.application.authorization.userpermission.dto.*;
import com.uibuilder.commons.search.SearchCriteria;
import com.uibuilder.commons.search.SearchFields;

public interface IUserpermissionAppService {

	public CreateUserpermissionOutput create(CreateUserpermissionInput userpermission);
	
	public boolean checkIfPermissionAlreadyAssigned(UserEntity foundUser,PermissionEntity foundPermission);
    
    void delete(UserpermissionId userpermissionId, Long tenantId);

    public UpdateUserpermissionOutput update(UserpermissionId userpermissionId , UpdateUserpermissionInput input);

    public FindUserpermissionByIdOutput findById(UserpermissionId userpermissionId);
    
    public FindUserpermissionByIdOutput findByIdAndTenantId(UserpermissionId userpermissionId, Long tenantId);

    public List<FindUserpermissionByIdOutput> find(SearchCriteria search, Pageable pageable) throws Exception;
	
    public GetUserOutput getUser(UserpermissionId userpermissionId, Long tenantId);

    public GetPermissionOutput getPermission(UserpermissionId userpermissionId, Long tenantId);
    
    public BooleanBuilder search(SearchCriteria search) throws Exception;
    
    public BooleanBuilder searchAllProperties(QUserpermissionEntity userpermission,String value,String operator);
    
    public void checkProperties(List<String> list) throws Exception;
    
    public BooleanBuilder searchSpecificProperty(QUserpermissionEntity userpermission,List<String> list,String value,String operator);
    
    public BooleanBuilder searchKeyValuePair(QUserpermissionEntity userpermission, Map<String,SearchFields> map,Map<String,String> joinColumns);
    
    public UserpermissionId parseUserpermissionKey(String keysString);
    
}
