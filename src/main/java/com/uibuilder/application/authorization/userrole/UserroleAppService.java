package com.uibuilder.application.authorization.userrole;

import com.uibuilder.domain.model.QUserroleEntity;
import com.uibuilder.domain.model.UserroleEntity;
import com.uibuilder.domain.model.UserroleId;
import com.uibuilder.domain.organization.IOrganizationManager;
import com.uibuilder.domain.authorization.user.IUserManager;
import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.model.RoleEntity;
import com.uibuilder.commons.logging.LoggingHelper;
import com.querydsl.core.BooleanBuilder;
import com.uibuilder.application.authorization.user.IUserAppService;
import com.uibuilder.application.authorization.userrole.dto.*;
import com.uibuilder.commons.search.*;
import com.uibuilder.domain.authorization.role.IRoleManager;
import com.uibuilder.domain.authorization.userrole.IUserroleManager;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Page; 
import org.springframework.data.domain.Pageable; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;

@Service
@Validated
public class UserroleAppService implements IUserroleAppService {

	static final int case1=1;
	static final int case2=2;
	static final int case3=3;

	@Autowired
	private IUserroleManager _userroleManager;
	
	@Autowired
	@Lazy
	private IUserAppService _userAppService;
	
	@Autowired
	private IOrganizationManager _organizationManager;

	@Autowired
	private IUserManager _userManager;

	@Autowired
	private IRoleManager _roleManager;

	@Autowired
	private IUserroleMapper mapper;

	@Autowired
	private LoggingHelper logHelper;

	@Transactional(propagation = Propagation.REQUIRED)
	public CreateUserroleOutput create(CreateUserroleInput input) {

		UserroleEntity userrole = mapper.createUserroleInputToUserroleEntity(input);
		userrole.setOrganization(_organizationManager.findById(input.getTenantId()));
		
		if(input.getUserId() != null || input.getRoleId() != null)
		{
			UserEntity foundUser = _userManager.findByIdAndTenantId(input.getUserId(), input.getTenantId());
			RoleEntity foundRole = _roleManager.findByIdAndTenantId(input.getRoleId(), input.getTenantId());

			if(foundUser!=null || foundRole!=null)
			{			
				if(!checkIfRoleAlreadyAssigned(foundUser, foundRole))
				{
					//					userrole.setRole(foundRole);
					//					userrole.setUser(foundUser);
					foundUser.addUserrole(userrole);
					foundRole.addUserrole(userrole);
					
			//		UserroleEntity createdUserrole = _userroleManager.create(userrole);
					return mapper.userAndRoleEntityToCreateUserroleOutput(foundUser, foundRole);
				}
			}
		}
		
		return null;
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public UpdateUserroleOutput update(UserroleId userroleId , UpdateUserroleInput input) {

		UserroleEntity userrole = mapper.updateUserroleInputToUserroleEntity(input);
		userrole.setOrganization(_organizationManager.findById(input.getTenantId()));
		
		if(input.getUserId()!=null || input.getRoleId()!=null)
		{
			UserEntity foundUser = _userManager.findByIdAndTenantId(input.getUserId(), input.getTenantId());
			RoleEntity foundRole = _roleManager.findByIdAndTenantId(input.getRoleId(), input.getTenantId());

			if(foundUser!=null || foundRole!=null)
			{			
				if(checkIfRoleAlreadyAssigned(foundUser, foundRole))
				{
					userrole.setRole(foundRole);
					userrole.setUser(foundUser);

					UserroleEntity updatedUserrole = _userroleManager.create(userrole);
					return mapper.userroleEntityToUpdateUserroleOutput(updatedUserrole);
				}
			}
		}
		return null;

	}

	public boolean checkIfRoleAlreadyAssigned(UserEntity foundUser,RoleEntity foundRole)
	{
		Set<UserroleEntity> userRole = foundUser.getUserroleSet();

		Iterator rIterator = userRole.iterator();
		while (rIterator.hasNext()) { 
			UserroleEntity ur = (UserroleEntity) rIterator.next();
			if (ur.getRole() == foundRole) {
				return true;
			}
		}

		return false;
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(UserroleId userroleId, Long tenantId) {

		UserroleEntity existing = _userroleManager.findByIdAndTenantId(userroleId, tenantId) ; 
		RoleEntity role = _roleManager.findByIdAndTenantId(userroleId.getRoleId(), tenantId);
		UserEntity user = _userManager.findByIdAndTenantId(userroleId.getUserId(), tenantId);

		role.removeUserrole(existing);
		user.removeUserrole(existing);
		//	_userroleManager.delete(existing);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserroleByIdOutput findById(UserroleId userroleId) {

		UserroleEntity foundUserrole = _userroleManager.findById(userroleId);
		if (foundUserrole == null)  
			return null ; 

		FindUserroleByIdOutput output=mapper.userroleEntityToFindUserroleByIdOutput(foundUserrole); 
		return output;
	}
	
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserroleByIdOutput findByIdAndTenantId(UserroleId userroleId, Long tenantId) {

		UserroleEntity foundUserrole = _userroleManager.findByIdAndTenantId(userroleId, tenantId);
		if (foundUserrole == null)  
			return null ; 

		FindUserroleByIdOutput output=mapper.userroleEntityToFindUserroleByIdOutput(foundUserrole); 
		return output;
	}
	
	//User
	// ReST API Call - GET /userrole/1/user
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public GetUserOutput getUser(UserroleId userroleId, Long tenantId) {

		UserroleEntity foundUserrole = _userroleManager.findByIdAndTenantId(userroleId, tenantId);
		if (foundUserrole == null) {
			logHelper.getLogger().error("There does not exist a userrole wth a id=%s", userroleId);
			return null;
		}
		UserEntity re = _userroleManager.getUser(userroleId, tenantId);
		return mapper.userEntityToGetUserOutput(re, foundUserrole);
	}

	//Role
	// ReST API Call - GET /userrole/1/role
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public GetRoleOutput getRole(UserroleId userroleId, Long tenantId) {

		UserroleEntity foundUserrole = _userroleManager.findByIdAndTenantId(userroleId, tenantId);
		if (foundUserrole == null) {
			logHelper.getLogger().error("There does not exist a userrole wth a id=%s", userroleId);
			return null;
		}
		RoleEntity re = _userroleManager.getRole(userroleId, tenantId);
		return mapper.roleEntityToGetRoleOutput(re, foundUserrole);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<FindUserroleByIdOutput> find(SearchCriteria search, Pageable pageable) throws Exception  {

		Page<UserroleEntity> foundUserrole = _userroleManager.findAll(search(search), pageable);
		List<UserroleEntity> userroleList = foundUserrole.getContent();
		Iterator<UserroleEntity> userroleIterator = userroleList.iterator(); 
		List<FindUserroleByIdOutput> output = new ArrayList<>();

		while (userroleIterator.hasNext()) {
			output.add(mapper.userroleEntityToFindUserroleByIdOutput(userroleIterator.next()));
		}
		return output;
	}

	public BooleanBuilder search(SearchCriteria search) throws Exception {

		QUserroleEntity userrole= QUserroleEntity.userroleEntity;
		if(search != null) {
			if(search.getType()==case1)
			{
				return searchAllProperties(userrole, search.getValue(),search.getOperator());
			}
			else if(search.getType()==case2)
			{
				List<String> keysList = new ArrayList<String>();
				for(SearchFields f: search.getFields())
				{
					keysList.add(f.getFieldName());
				}
				checkProperties(keysList);
				return searchSpecificProperty(userrole,keysList,search.getValue(),search.getOperator());
			}
			else if(search.getType()==case3)
			{
				Map<String,SearchFields> map = new HashMap<>();
				for(SearchFields fieldDetails: search.getFields())
				{
					map.put(fieldDetails.getFieldName(),fieldDetails);
				}
				
				List<String> keysList = new ArrayList<String>(map.keySet());
				checkProperties(keysList);
				Map<String, String> joinColumn = search.getJoinColumns();
				if(joinColumn ==null) {
					joinColumn = new HashMap<String, String>();
				}
				
				UserEntity loggedInUser =  _userAppService.getUser();
				joinColumn.put("tenantId", loggedInUser.getOrganization().getId().toString());
				return searchKeyValuePair(userrole, map,joinColumn);
			}

		}
		return null;
	}

	public BooleanBuilder searchAllProperties(QUserroleEntity userrole,String value,String operator) {
		BooleanBuilder builder = new BooleanBuilder();

		if(operator.equals("contains")) {
		}
		else if(operator.equals("equals"))
		{
			if(value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
			}
			else if(StringUtils.isNumeric(value)){
			}
			else if(SearchUtils.stringToDate(value)!=null) {
			}
		}

		return builder;
	}

	public void checkProperties(List<String> list) throws Exception  {
		for (int i = 0; i < list.size(); i++) {
			if(!(list.get(i).replace("%20","").trim().equals("tenantId")||
					list.get(i).replace("%20","").trim().equals("userId")||
					list.get(i).replace("%20","").trim().equals("role") ||
					list.get(i).replace("%20","").trim().equals("roleId") ||
					list.get(i).replace("%20","").trim().equals("user"))) 
			{
				throw new Exception("Wrong URL Format: Property " + list.get(i) + " not found!" );
			}
		}
	}

	public BooleanBuilder searchSpecificProperty(QUserroleEntity userrole,List<String> list,String value,String operator)  {
		BooleanBuilder builder = new BooleanBuilder();

		for (int i = 0; i < list.size(); i++) {
			if(list.get(i).replace("%20","").trim().equals("userId")) {
				builder.or(userrole.user.id.eq(Long.parseLong(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("roleId")) {
				builder.or(userrole.role.id.eq(Long.parseLong(value)));
			}
		}
		return builder;
	}

	public BooleanBuilder searchKeyValuePair(QUserroleEntity userrole, Map<String,SearchFields> map,Map<String,String> joinColumns) {
		BooleanBuilder builder = new BooleanBuilder();

		for (Map.Entry<String, String> joinCol : joinColumns.entrySet()) {
			if(joinCol != null && joinCol.getKey().equals("userId")) {
				builder.and(userrole.user.id.eq(Long.parseLong(joinCol.getValue())));
			}
		}
		for (Map.Entry<String, String> joinCol : joinColumns.entrySet()) {
			if(joinCol != null && joinCol.getKey().equals("roleId")) {
				builder.and(userrole.role.id.eq(Long.parseLong(joinCol.getValue())));
			}
		}
		for (Map.Entry<String, String> joinCol : joinColumns.entrySet()) {
			if(joinCol != null && joinCol.getKey().equals("tenantId")) {
				builder.and(userrole.organization.id.eq(Long.parseLong(joinCol.getValue())));
			}
		}
		return builder;
	}

	public UserroleId parseUserroleKey(String keysString) {

		String[] keyEntries = keysString.split(",");
		UserroleId userroleId = new UserroleId();

		Map<String,String> keyMap = new HashMap<String,String>();
		if(keyEntries.length > 1) {
			for(String keyEntry: keyEntries)
			{
				String[] keyEntryArr = keyEntry.split(":");
				if(keyEntryArr.length > 1) {
					keyMap.put(keyEntryArr[0], keyEntryArr[1]);					
				}
				else {
					return null;
				}
			}
		}
		else {
			return null;
		}

		userroleId.setRoleId(Long.valueOf(keyMap.get("roleId")));
		userroleId.setUserId(Long.valueOf(keyMap.get("userId")));
		return userroleId;

	}	

}


