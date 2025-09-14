package com.uibuilder.application.authorization.user;

import org.springframework.data.domain.Pageable;

import com.uibuilder.domain.model.QUserEntity;
import com.uibuilder.domain.model.UserEntity;
import com.querydsl.core.BooleanBuilder;
import com.uibuilder.application.authorization.user.dto.*;
import com.uibuilder.commons.search.SearchCriteria;
import com.uibuilder.commons.search.SearchFields;

import java.util.List;
import java.util.Map;

public interface IUserAppService {

	public CreateUserOutput create(CreateUserInput user, String clientUrl) throws Exception;
	
	public UserEntity getUser();
	
	public String getAuthorizationToken();
	
	public UserProfile getProfile();

//	public RoleEntity findRoleByUser(UserEntity foundUser);
	
	public FindUserByNameOutput findByUserNameAndTenantId(String userName, Long tenantId);

	public FindUserByNameOutput findByUserName(String userName);
	
	public FindUserByNameOutput findByEmailAddressAndTenantId(String emailAddress, Long tenantId);
	
	public FindUserByNameOutput findByEmailAddress(String emailAddress);
	
	public void updateUserData(FindUserWithAllFieldsByIdOutput user);
	
	public UserProfile updateUserProfile(FindUserWithAllFieldsByIdOutput user, UserProfile userProfile);
	
	public FindUserWithAllFieldsByIdOutput findWithAllFieldsByIdAndTenantId(Long userId, Long tenantId);

	public FindUserWithAllFieldsByIdOutput findWithAllFieldsById(Long userId);

    void delete(Long id, Long tenantId);

    public UpdateUserOutput update(Long userId, UpdateUserInput input);

    public FindUserByIdOutput findById(Long id);
    
    public FindUserByIdOutput findByIdAndTenantId(Long id, Long tenantId);

    public List<FindUserByIdOutput> find(SearchCriteria search, Pageable pageable) throws Exception;
    
    public BooleanBuilder search(SearchCriteria search) throws Exception;
    
    public BooleanBuilder searchAllProperties(QUserEntity user,String value,String operator);
    
    public void checkProperties(List<String> list) throws Exception;
    
    public BooleanBuilder searchSpecificProperty(QUserEntity user,List<String> list,String value,String operator);
    
    public BooleanBuilder searchKeyValuePair(QUserEntity user, Map<String,SearchFields> map,Map<String,String> joinColumns);
    
    public Boolean checkIsAdmin(UserEntity user);
    
    public Map<String,String> parseUserpermissionJoinColumn(String keysString);
    
    public Map<String,String> parseUserroleJoinColumn(String keysString);
    
}
