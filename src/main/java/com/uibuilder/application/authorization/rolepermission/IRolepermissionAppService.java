package com.uibuilder.application.authorization.rolepermission;

import java.util.List;
import java.util.Map;

import com.uibuilder.domain.model.QRolepermissionEntity;
import com.uibuilder.domain.model.RolepermissionId;
import com.querydsl.core.BooleanBuilder;
import com.uibuilder.application.authorization.rolepermission.dto.CreateRolepermissionInput;
import com.uibuilder.application.authorization.rolepermission.dto.CreateRolepermissionOutput;
import com.uibuilder.application.authorization.rolepermission.dto.FindRolepermissionByIdOutput;
import com.uibuilder.application.authorization.rolepermission.dto.GetPermissionOutput;
import com.uibuilder.application.authorization.rolepermission.dto.GetRoleOutput;
import com.uibuilder.application.authorization.rolepermission.dto.UpdateRolepermissionInput;
import com.uibuilder.application.authorization.rolepermission.dto.UpdateRolepermissionOutput;
import com.uibuilder.commons.search.SearchCriteria;
import com.uibuilder.commons.search.SearchFields;

import org.springframework.data.domain.Pageable;

public interface IRolepermissionAppService {

	public CreateRolepermissionOutput create(CreateRolepermissionInput rolepermission);

    void delete(RolepermissionId rolepermissionId, Long tenantId);

    public UpdateRolepermissionOutput update(RolepermissionId rolepermissionId , UpdateRolepermissionInput input);

    public FindRolepermissionByIdOutput findById(RolepermissionId rolepermissionId);
    
    public FindRolepermissionByIdOutput findByIdAndTenantId(RolepermissionId rolepermissionId, Long tenantId);

    public List<FindRolepermissionByIdOutput> find(SearchCriteria search, Pageable pageable) throws Exception;
	
    public GetPermissionOutput getPermission(RolepermissionId rolepermissionId, Long tenantId);
    
    public GetRoleOutput getRole(RolepermissionId rolepermissionId, Long tenantId);
    
    public BooleanBuilder search(SearchCriteria search) throws Exception;
    
    public BooleanBuilder searchAllProperties(QRolepermissionEntity rolepermission,String value,String operator);
    
    public void checkProperties(List<String> list) throws Exception;
    
    public BooleanBuilder searchSpecificProperty(QRolepermissionEntity rolepermission,List<String> list,String value,String operator);
    
    public BooleanBuilder searchKeyValuePair(QRolepermissionEntity rolepermission, Map<String,SearchFields> map,Map<String,String> joinColumns);

    public RolepermissionId parseRolepermissionKey(String keysString);
    
    
}
