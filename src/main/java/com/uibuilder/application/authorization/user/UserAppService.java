package com.uibuilder.application.authorization.user;

import com.uibuilder.application.keycloak.KeycloakService;
import com.uibuilder.domain.authorization.user.IUserManager;
import com.uibuilder.domain.irepository.IUserRepository;
import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.model.UserroleEntity;
import com.uibuilder.domain.organization.IOrganizationManager;
import com.uibuilder.security.SecurityUtils;
import com.uibuilder.domain.model.OrganizationEntity;
import com.uibuilder.domain.model.QUserEntity;
import com.querydsl.core.BooleanBuilder;
import com.uibuilder.application.authorization.user.dto.*;
import com.uibuilder.commons.search.SearchCriteria;
import com.uibuilder.commons.search.SearchFields;
import com.uibuilder.commons.search.SearchUtils;
import com.uibuilder.email.application.mail.IEmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;
import org.keycloak.representations.idm.UserRepresentation;

import java.util.*;

import javax.persistence.EntityExistsException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

@Service
@Validated
public class UserAppService implements IUserAppService {
	
	public static final long PASSWORD_TOKEN_EXPIRATION_TIME = 3_600_000; // 1 hour86400000

	static final int case1=1;
	static final int case2=2;
	static final int case3=3;

	@Autowired
	private IUserManager _userManager;

	@Autowired
	private IUserRepository userRepository;

	@Autowired
	private IUserMapper mapper;
	
	@Autowired
	private IOrganizationManager _organizationManager;

    @Autowired
    private IEmailService _emailService;
    
	@Autowired
	private SecurityUtils securityUtils;
	
	@Autowired
	private KeycloakService keycloakService;


	@Transactional(readOnly = true)
	public UserEntity getUser() {
		return userRepository.findByUserName(SecurityUtils.getCurrentUserLogin().orElse(null));
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public String getAuthorizationToken() {
		return securityUtils.getAuthorizationToken();
	}
	
	public UserProfile getProfile() {
		UserEntity userEntity = getUser();
		FindUserByIdOutput user = findByIdAndTenantId(Long.valueOf(userEntity.getId()), userEntity.getOrganization().getId());

		UserRepresentation keycloakUser = keycloakService.getUser(user.getKeycloakId());
		UserProfile userProfile = new UserProfile();
		userProfile.setFirstName(keycloakUser.getFirstName());
		userProfile.setLastName(keycloakUser.getLastName());
		userProfile.setGithubUsername(user.getGithubUsername());
		userProfile.setPhoneNumber(user.getPhoneNumber());
		userProfile.setUserName(keycloakUser.getUsername());
		userProfile.setEmailAddress(keycloakUser.getEmail());
		return userProfile;
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public CreateUserOutput create(CreateUserInput input, String clientUrl) throws Exception {
		UserRepresentation userRepresentation = new UserRepresentation();
		userRepresentation.setUsername(input.getUserName());
		userRepresentation.setFirstName(input.getFirstName());
		userRepresentation.setLastName(input.getLastName());
		userRepresentation.setEmail(input.getEmailAddress());
		userRepresentation.setEnabled(input.getIsActive());
	//	userRepresentation.setEmailVerified(true);
		List<String> actions = new ArrayList<String>();
		actions.add("VERIFY_EMAIL"); 
		userRepresentation.setRequiredActions(actions);
		userRepresentation.setCredentials(keycloakService.getCredentials(input.getPassword(), false));
		Response res = keycloakService.createUser(userRepresentation);
		if(res != null && res.getStatus() != Status.CREATED.getStatusCode()) {
			if(res.getStatus() == Status.CONFLICT.getStatusCode()) {
				throw new EntityExistsException(
						String.format("There already exists a user with a name=%s", input.getUserName()));
			}
			return null;
		}
		String userId = res.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
		UserEntity user = mapper.createUserInputToUserEntity(input);
		
		user.setKeycloakId(userId);
		user.setOrganization(_organizationManager.findByName(input.getTenant()));
		user.setCreatedAt(new Date());
		UserEntity createdUser = _userManager.create(user);

		CreateUserOutput output = mapper.userEntityToCreateUserOutput(createdUser);
		
		if(clientUrl !=null) {
			keycloakService.sendVerificationEmail(userId);
		}
		
		return output;
	}
	
	private void sendVerificationEmail(String clientUrl, String emailAddress) {

        String subject = "Welcome to fastCode";
        String emailText =
            "To access your account, click the link below:\n" +
            clientUrl;
        
        _emailService.sendEmail(_emailService.buildEmail(emailAddress, subject, emailText, "fastCode"));
    }
	
	public OrganizationEntity createOrganizationEntity(UserEntity user) {
		OrganizationEntity organization = new OrganizationEntity();
		organization.setName(user.getUserName());
		
		return  _organizationManager.create(organization);
		
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public UpdateUserOutput update(Long userId, UpdateUserInput input) {
		UserRepresentation userRepresentation = new UserRepresentation();
		userRepresentation.setFirstName(input.getFirstName());
		userRepresentation.setLastName(input.getLastName());
		userRepresentation.setEmail(input.getEmailAddress());
		userRepresentation.setEnabled(input.getIsActive());
		userRepresentation.setId(input.getKeycloakId());
		boolean res = keycloakService.updateUser(userRepresentation);
		if(!res) {
			return null;
		}

		UserEntity user = mapper.updateUserInputToUserEntity(input);
		user.setOrganization(_organizationManager.findById(input.getTenantId()));
	
	    UserEntity updatedUser = _userManager.update(user);
		UpdateUserOutput output =  mapper.userEntityToUpdateUserOutput(updatedUser);
		
		return output;
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(Long userId, Long tenantId) {

		UserEntity existing = _userManager.findByIdAndTenantId(userId, tenantId);
		Response res = keycloakService.deleteUser(existing.getKeycloakId());
		if(res.getStatus() != Status.NO_CONTENT.getStatusCode()) {
			return;
		}
		_userManager.delete(existing);

	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserByIdOutput findById(Long userId) {

		UserEntity foundUser = _userManager.findById(userId);
		if (foundUser == null)  
			return null ; 

		FindUserByIdOutput output = mapper.userEntityToFindUserByIdOutput(foundUser); 
		
		return output;
	}
	
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserByIdOutput findByIdAndTenantId(Long userId, Long tenantId) {

		UserEntity foundUser = _userManager.findByIdAndTenantId(userId, tenantId);
		if (foundUser == null)  
			return null ; 

		FindUserByIdOutput output = mapper.userEntityToFindUserByIdOutput(foundUser); 
		
		return output;
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserByNameOutput findByUserNameAndTenantId(String userName, Long tenantId) {
       
		UserEntity foundUser = _userManager.findByUserNameAndTenantId(userName, tenantId);
		if (foundUser == null) {
			return null;
		}
		
		return  mapper.userEntityToFindUserByNameOutput(foundUser);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserByNameOutput findByUserNameAndTenantName(String userName, String tenantName) {
		
		UserEntity foundUser = _userManager.findByUserNameAndTenantName(userName, tenantName);
		if (foundUser == null) {
			return null;
		}
		
		return  mapper.userEntityToFindUserByNameOutput(foundUser);
	}
	
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserByNameOutput findByUserName(String userName) {
       
		UserEntity foundUser = _userManager.findByUserName(userName);
		if (foundUser == null) {
			return null;
		}
		
		return  mapper.userEntityToFindUserByNameOutput(foundUser);
	}
	
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserByNameOutput findByEmailAddressAndTenantId(String emailAddress, Long tenantId) {

		UserEntity foundUser = _userManager.findByEmailAddressAndTenantId(emailAddress, tenantId);
		if (foundUser == null) {
			return null;
		}
	
		return  mapper.userEntityToFindUserByNameOutput(foundUser);
	}
	
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserByNameOutput findByEmailAddress(String emailAddress) {

		UserEntity foundUser = _userManager.findByEmailAddress(emailAddress);
		if (foundUser == null) {
			return null;
		}
	
		return  mapper.userEntityToFindUserByNameOutput(foundUser);
	}
	
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public void updateUserData(FindUserWithAllFieldsByIdOutput user)
	{
		UserEntity foundUser = mapper.findUserWithAllFieldsByIdOutputToUserEntity(user);
		foundUser.setOrganization(_organizationManager.findById(user.getTenantId()));
		
		_userManager.update(foundUser);
	}
	
	public UserProfile updateUserProfile(FindUserWithAllFieldsByIdOutput user, UserProfile userProfile)
	{
		UserRepresentation userRepresentation = new UserRepresentation();
		userRepresentation.setFirstName(userProfile.getFirstName());
		userRepresentation.setLastName(userProfile.getLastName());
		userRepresentation.setEmail(userProfile.getEmailAddress());
		userRepresentation.setUsername(userProfile.getUserName());
		userRepresentation.setId(user.getKeycloakId());
		boolean res = keycloakService.updateUser(userRepresentation);
		if(!res) {
			return null;
		}
		
		UpdateUserInput userInput = mapper.findUserWithAllFieldsByIdOutputAndUserProfileToUpdateUserInput(user, userProfile);
		userInput.setTenantId(user.getTenantId());
		UpdateUserOutput output = update(user.getId(),userInput);
		
		return mapper.updateUserOutputToUserProfile(output);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserWithAllFieldsByIdOutput findWithAllFieldsByIdAndTenantId(Long userId, Long tenantId) {

		UserEntity foundUser = _userManager.findByIdAndTenantId(userId, tenantId);
		if (foundUser == null)  
			return null ; 
		
		FindUserWithAllFieldsByIdOutput output = mapper.userEntityToFindUserWithAllFieldsByIdOutput(foundUser); 
		
		return output;
	}
	
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindUserWithAllFieldsByIdOutput findWithAllFieldsById(Long userId) {
	
		UserEntity foundUser = _userManager.findById(userId);
		if (foundUser == null)  
			return null ; 
//		RoleEntity role = findRoleByUser(foundUser);
		
		FindUserWithAllFieldsByIdOutput output=mapper.userEntityToFindUserWithAllFieldsByIdOutput(foundUser); 
	
		return output;
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<FindUserByIdOutput> find(SearchCriteria search, Pageable pageable) throws Exception  {

		Page<UserEntity> foundUser = _userManager.findAll(search(search), pageable);
		List<UserEntity> userList = foundUser.getContent();
		Iterator<UserEntity> userIterator = userList.iterator(); 
		List<FindUserByIdOutput> output = new ArrayList<>();

		while (userIterator.hasNext()) {
			UserEntity user = userIterator.next();
		//	RoleEntity role = findRoleByUser(user);
			FindUserByIdOutput obj = mapper.userEntityToFindUserByIdOutput(user);
			
			output.add(obj);
		}
		return output;
	}

	public BooleanBuilder search(SearchCriteria search) throws Exception {

		QUserEntity user= QUserEntity.userEntity;
		if(search != null) {
			if(search.getType()==case1)
			{
				return searchAllProperties(user, search.getValue(),search.getOperator());
			}
			else if(search.getType()==case2)
			{
				List<String> keysList = new ArrayList<String>();
				for(SearchFields f: search.getFields())
				{
					keysList.add(f.getFieldName());
				}
				checkProperties(keysList);
				return searchSpecificProperty(user,keysList,search.getValue(),search.getOperator());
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
				
				UserEntity loggedInUser =  getUser();
				joinColumn.put("tenantId", loggedInUser.getOrganization().getId().toString());
				return searchKeyValuePair(user, map,joinColumn);
			}

		}
		return null;
	}

	public BooleanBuilder searchAllProperties(QUserEntity user,String value,String operator) {
		BooleanBuilder builder = new BooleanBuilder();

		if(operator.equals("contains")) {
			builder.or(user.authenticationSource.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.emailAddress.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.emailConfirmationCode.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.firstName.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.isPhoneNumberConfirmed.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.lastName.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.password.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.phoneNumber.likeIgnoreCase("%"+ value + "%"));
			builder.or(user.userName.likeIgnoreCase("%"+ value + "%"));
		}
		else if(operator.equals("equals"))
		{
			builder.or(user.authenticationSource.eq(value));
			builder.or(user.emailAddress.eq(value));
			builder.or(user.emailConfirmationCode.eq(value));
			builder.or(user.firstName.eq(value));
			builder.or(user.isPhoneNumberConfirmed.eq(value));
			builder.or(user.lastName.eq(value));
			builder.or(user.password.eq(value));
			builder.or(user.phoneNumber.eq(value));
			builder.or(user.userName.eq(value));
			if(value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
				builder.or(user.isActive.eq(Boolean.parseBoolean(value)));
				builder.or(user.isEmailConfirmed.eq(Boolean.parseBoolean(value)));
				builder.or(user.isLockoutEnabled.eq(Boolean.parseBoolean(value)));
				builder.or(user.isTwoFactorEnabled.eq(Boolean.parseBoolean(value)));
			}
			else if(StringUtils.isNumeric(value)){
				builder.or(user.accessFailedCount.eq(Integer.valueOf(value)));
				builder.or(user.profilePictureId.eq(Long.valueOf(value)));
			}
			else if(SearchUtils.stringToDate(value)!=null) {
				builder.or(user.lastLoginTime.eq(SearchUtils.stringToDate(value)));
				builder.or(user.lockoutEndDateUtc.eq(SearchUtils.stringToDate(value)));
			}
		}

		return builder;
	}

	public void checkProperties(List<String> list) throws Exception  {
		for (int i = 0; i < list.size(); i++) {
			if(!(
					list.get(i).replace("%20","").trim().equals("roleId") ||

					list.get(i).replace("%20","").trim().equals("accessFailedCount") ||
					list.get(i).replace("%20","").trim().equals("authenticationSource") ||
					list.get(i).replace("%20","").trim().equals("emailAddress") ||
					list.get(i).replace("%20","").trim().equals("emailConfirmationCode") ||
					list.get(i).replace("%20","").trim().equals("firstName") ||
					list.get(i).replace("%20","").trim().equals("id") ||
					list.get(i).replace("%20","").trim().equals("tenantId") ||
					list.get(i).replace("%20","").trim().equals("isEmailConfirmed") ||
					list.get(i).replace("%20","").trim().equals("isLockoutEnabled") ||
					list.get(i).replace("%20","").trim().equals("isPhoneNumberConfirmed") ||
					list.get(i).replace("%20","").trim().equals("lastLoginTime") ||
					list.get(i).replace("%20","").trim().equals("lastName") ||
					list.get(i).replace("%20","").trim().equals("lockoutEndDateUtc") ||
					list.get(i).replace("%20","").trim().equals("isActive") ||
					list.get(i).replace("%20","").trim().equals("password") ||
					list.get(i).replace("%20","").trim().equals("passwordResetCode") ||
					list.get(i).replace("%20","").trim().equals("phoneNumber") ||
					list.get(i).replace("%20","").trim().equals("profilePictureId") ||
					list.get(i).replace("%20","").trim().equals("userrole") ||
					list.get(i).replace("%20","").trim().equals("isTwoFactorEnabled") ||
					list.get(i).replace("%20","").trim().equals("userName") ||
					list.get(i).replace("%20","").trim().equals("userpermission")
					)) 
			{
				throw new Exception("Wrong URL Format: Property " + list.get(i) + " not found!" );
			}
		}
	}

	public BooleanBuilder searchSpecificProperty(QUserEntity user,List<String> list,String value,String operator)  {
		BooleanBuilder builder = new BooleanBuilder();

		for (int i = 0; i < list.size(); i++) {

			if(list.get(i).replace("%20","").trim().equals("accessFailedCount")) {
				if(operator.equals("equals") && StringUtils.isNumeric(value))
					builder.or(user.accessFailedCount.eq(Integer.valueOf(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("authenticationSource")) {
				if(operator.equals("contains"))
					builder.or(user.authenticationSource.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.authenticationSource.eq(value));
			}
			if(list.get(i).replace("%20","").trim().equals("emailAddress")) {
				if(operator.equals("contains"))
					builder.or(user.emailAddress.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals)"))
					builder.or(user.emailAddress.eq(value));
			}
			if(list.get(i).replace("%20","").trim().equals("emailConfirmationCode")) {
				if(operator.equals("contains"))
					builder.or(user.emailConfirmationCode.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.emailConfirmationCode.eq(value));
			}
			if(list.get(i).replace("%20","").trim().equals("firstName")) {
				if(operator.equals("contains"))
					builder.or(user.firstName.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.firstName.eq(value));
			}
			if(list.get(i).replace("%20","").trim().equals("isEmailConfirmed")) {
				if(operator.equals("equals") && (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")))
					builder.or(user.isEmailConfirmed.eq(Boolean.parseBoolean(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("isLockoutEnabled")) {
				if(operator.equals("equals") && (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")))
					builder.or(user.isLockoutEnabled.eq(Boolean.parseBoolean(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("isPhoneNumberConfirmed")) {
				if(operator.equals("contains"))
					builder.or(user.isPhoneNumberConfirmed.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.isPhoneNumberConfirmed.eq(value));
			}
			if(list.get(i).replace("%20","").trim().equals("lastLoginTime")) {
				if(operator.equals("equals") && SearchUtils.stringToDate(value)!=null)
					builder.or(user.lastLoginTime.eq(SearchUtils.stringToDate(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("lastName")) {
				if(operator.equals("contains"))
					builder.or(user.lastName.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.lastName.eq(value));
			}
			if(list.get(i).replace("%20","").trim().equals("lockoutEndDateUtc")) {
				if(operator.equals("equals") && SearchUtils.stringToDate(value)!=null)
					builder.or(user.lockoutEndDateUtc.eq(SearchUtils.stringToDate(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("isActive")) {
				if(operator.equals("equals") && (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")))
					builder.or(user.isActive.eq(Boolean.parseBoolean(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("password")) {
				if(operator.equals("contains"))
					builder.or(user.password.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.password.eq(value));
			}
			
			if(list.get(i).replace("%20","").trim().equals("phoneNumber")) {
				if(operator.equals("contains"))
					builder.or(user.phoneNumber.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.phoneNumber.eq(value));
			}
			if(list.get(i).replace("%20","").trim().equals("profilePictureId")) {
				if(operator.equals("equals") && StringUtils.isNumeric(value))
					builder.or(user.profilePictureId.eq(Long.valueOf(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("isTwoFactorEnabled")) {
				if(operator.equals("equals") && (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")))
					builder.or(user.isTwoFactorEnabled.eq(Boolean.parseBoolean(value)));
			}
			if(list.get(i).replace("%20","").trim().equals("userName")) {
				if(operator.equals("contains"))
					builder.or(user.userName.likeIgnoreCase("%"+ value + "%"));
				else if(operator.equals("equals"))
					builder.or(user.userName.eq(value));
			}

		}
		return builder;
	}

	public BooleanBuilder searchKeyValuePair(QUserEntity user, Map<String,SearchFields> map,Map<String,String> joinColumns) {
		BooleanBuilder builder = new BooleanBuilder();

		for (Map.Entry<String, SearchFields> details : map.entrySet()) {
			if(details.getKey().replace("%20","").trim().equals("accessFailedCount")) {
				if(details.getValue().getOperator().equals("equals") && StringUtils.isNumeric(details.getValue().getSearchValue()))
					builder.and(user.accessFailedCount.eq(Integer.valueOf(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && StringUtils.isNumeric(details.getValue().getSearchValue()))
					builder.and(user.accessFailedCount.ne(Integer.valueOf(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("range"))
				{
					if(StringUtils.isNumeric(details.getValue().getStartingValue()) && StringUtils.isNumeric(details.getValue().getEndingValue()))
						builder.and(user.accessFailedCount.between(Integer.valueOf(details.getValue().getStartingValue()), Long.valueOf(details.getValue().getEndingValue())));
					else if(StringUtils.isNumeric(details.getValue().getStartingValue()))
						builder.and(user.accessFailedCount.goe(Integer.valueOf(details.getValue().getStartingValue())));
					else if(StringUtils.isNumeric(details.getValue().getEndingValue()))
						builder.and(user.accessFailedCount.loe(Integer.valueOf(details.getValue().getEndingValue())));
				}
			}
			
			if(details.getKey().replace("%20","").trim().equals("emailAddress")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.emailAddress.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.emailAddress.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.emailAddress.ne(details.getValue().getSearchValue()));
			}
			if(details.getKey().replace("%20","").trim().equals("emailConfirmationCode")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.emailConfirmationCode.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.emailConfirmationCode.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.emailConfirmationCode.ne(details.getValue().getSearchValue()));
			}
			if(details.getKey().replace("%20","").trim().equals("firstName")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.firstName.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.firstName.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.firstName.ne(details.getValue().getSearchValue()));
			}
			if(details.getKey().replace("%20","").trim().equals("isEmailConfirmed")) {
				if(details.getValue().getOperator().equals("equals") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isEmailConfirmed.eq(Boolean.parseBoolean(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isEmailConfirmed.ne(Boolean.parseBoolean(details.getValue().getSearchValue())));
			}
			if(details.getKey().replace("%20","").trim().equals("isLockoutEnabled")) {
				if(details.getValue().getOperator().equals("equals") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isLockoutEnabled.eq(Boolean.parseBoolean(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isLockoutEnabled.ne(Boolean.parseBoolean(details.getValue().getSearchValue())));
			}
			if(details.getKey().replace("%20","").trim().equals("isPhoneNumberConfirmed")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.isPhoneNumberConfirmed.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.isPhoneNumberConfirmed.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.isPhoneNumberConfirmed.ne(details.getValue().getSearchValue()));
			}
			if(details.getKey().replace("%20","").trim().equals("lastLoginTime")) {
				if(details.getValue().getOperator().equals("equals") && SearchUtils.stringToDate(details.getValue().getSearchValue()) !=null)
					builder.and(user.lastLoginTime.eq(SearchUtils.stringToDate(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && SearchUtils.stringToDate(details.getValue().getSearchValue()) !=null)
					builder.and(user.lastLoginTime.ne(SearchUtils.stringToDate(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("range"))
				{
					Date startDate= SearchUtils.stringToDate(details.getValue().getStartingValue());
					Date endDate= SearchUtils.stringToDate(details.getValue().getEndingValue());
					if(startDate!=null && endDate!=null)	 
						builder.and(user.lastLoginTime.between(startDate,endDate));
					else if(endDate!=null)
						builder.and(user.lastLoginTime.loe(endDate));
					else if(startDate!=null)
						builder.and(user.lastLoginTime.goe(startDate));  
				}

			}
			if(details.getKey().replace("%20","").trim().equals("lastName")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.lastName.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.lastName.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.lastName.ne(details.getValue().getSearchValue()));
			}
			if(details.getKey().replace("%20","").trim().equals("lockoutEndDateUtc")) {
				if(details.getValue().getOperator().equals("equals") && SearchUtils.stringToDate(details.getValue().getSearchValue()) !=null)
					builder.and(user.lockoutEndDateUtc.eq(SearchUtils.stringToDate(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && SearchUtils.stringToDate(details.getValue().getSearchValue()) !=null)
					builder.and(user.lockoutEndDateUtc.ne(SearchUtils.stringToDate(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("range"))
				{
					Date startDate= SearchUtils.stringToDate(details.getValue().getStartingValue());
					Date endDate= SearchUtils.stringToDate(details.getValue().getEndingValue());
					if(startDate!=null && endDate!=null)	 
						builder.and(user.lockoutEndDateUtc.between(startDate,endDate));
					else if(endDate!=null)
						builder.and(user.lockoutEndDateUtc.loe(endDate));
					else if(startDate!=null)
						builder.and(user.lockoutEndDateUtc.goe(startDate));  
				}

			}
			if(details.getKey().replace("%20","").trim().equals("isActive")) {
				if(details.getValue().getOperator().equals("equals") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isActive.eq(Boolean.parseBoolean(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isActive.ne(Boolean.parseBoolean(details.getValue().getSearchValue())));
			}
			if(details.getKey().replace("%20","").trim().equals("password")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.password.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.password.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.password.ne(details.getValue().getSearchValue()));
			}
			
			if(details.getKey().replace("%20","").trim().equals("phoneNumber")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.phoneNumber.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.phoneNumber.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.phoneNumber.ne(details.getValue().getSearchValue()));
			}
			if(details.getKey().replace("%20","").trim().equals("profilePictureId")) {
				if(details.getValue().getOperator().equals("equals") && StringUtils.isNumeric(details.getValue().getSearchValue()))
					builder.and(user.profilePictureId.eq(Long.valueOf(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && StringUtils.isNumeric(details.getValue().getSearchValue()))
					builder.and(user.profilePictureId.ne(Long.valueOf(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("range"))
				{
					if(StringUtils.isNumeric(details.getValue().getStartingValue()) && StringUtils.isNumeric(details.getValue().getEndingValue()))
						builder.and(user.profilePictureId.between(Long.valueOf(details.getValue().getStartingValue()), Long.valueOf(details.getValue().getEndingValue())));
					else if(StringUtils.isNumeric(details.getValue().getStartingValue()))
						builder.and(user.profilePictureId.goe(Long.valueOf(details.getValue().getStartingValue())));
					else if(StringUtils.isNumeric(details.getValue().getEndingValue()))
						builder.and(user.profilePictureId.loe(Long.valueOf(details.getValue().getEndingValue())));
				}
			}
			if(details.getKey().replace("%20","").trim().equals("isTwoFactorEnabled")) {
				if(details.getValue().getOperator().equals("equals") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isTwoFactorEnabled.eq(Boolean.parseBoolean(details.getValue().getSearchValue())));
				else if(details.getValue().getOperator().equals("notEqual") && (details.getValue().getSearchValue().equalsIgnoreCase("true") || details.getValue().getSearchValue().equalsIgnoreCase("false")))
					builder.and(user.isTwoFactorEnabled.ne(Boolean.parseBoolean(details.getValue().getSearchValue())));
			}
			if(details.getKey().replace("%20","").trim().equals("userName")) {
				if(details.getValue().getOperator().equals("contains"))
					builder.and(user.userName.likeIgnoreCase("%"+ details.getValue().getSearchValue() + "%"));
				else if(details.getValue().getOperator().equals("equals"))
					builder.and(user.userName.eq(details.getValue().getSearchValue()));
				else if(details.getValue().getOperator().equals("notEqual"))
					builder.and(user.userName.ne(details.getValue().getSearchValue()));
			}
		}
		
		for (Map.Entry<String, String> joinCol : joinColumns.entrySet()) {
			if(joinCol != null && joinCol.getKey().equals("tenantId")) {
				builder.and(user.organization.id.eq(Long.parseLong(joinCol.getValue())));
			}
		}

		return builder;
	}

	public Boolean checkIsAdmin(UserEntity user)
	{
		Set<UserroleEntity> ure = user.getUserroleSet();
		Iterator<UserroleEntity> iterator = ure.iterator();
		while(iterator.hasNext())
		{
			UserroleEntity ur = (UserroleEntity) iterator.next();
			if(ur.getRole().getName().equals("ROLE_Admin"))
				return true;
		}

		return false;
	}

	public Map<String,String> parseUserpermissionJoinColumn(String keysString) {

		Map<String,String> joinColumnMap = new HashMap<String,String>();
		joinColumnMap.put("userId", keysString);
		return joinColumnMap;
	}

	public Map<String,String> parseUserroleJoinColumn(String keysString) {

		Map<String,String> joinColumnMap = new HashMap<String,String>();
		joinColumnMap.put("userId", keysString);
		return joinColumnMap;

	}

}

