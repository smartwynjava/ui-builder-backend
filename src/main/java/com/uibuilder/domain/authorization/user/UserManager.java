package com.uibuilder.domain.authorization.user;

import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.irepository.IUserpermissionRepository;
import com.uibuilder.domain.irepository.IRoleRepository;
import com.uibuilder.domain.irepository.IUserRepository;
import com.querydsl.core.types.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserManager implements IUserManager {

	@Autowired
    IUserRepository  _userRepository;
    
    @Autowired
	IUserpermissionRepository  _userpermissionRepository;
    
    @Autowired
	IRoleRepository  _roleRepository;
    
	public UserEntity create(UserEntity user) {
		user.setUserName(user.getUserName().toLowerCase());
		user.setEmailAddress(user.getEmailAddress().toLowerCase());
		return _userRepository.save(user);
	}

	public void delete(UserEntity user) {

		_userRepository.delete(user);	
	}

	public UserEntity update(UserEntity user) {

		user.setUserName(user.getUserName().toLowerCase());
		user.setEmailAddress(user.getEmailAddress().toLowerCase());
		return _userRepository.save(user);
	}

	public UserEntity findById(Long  userId) {
    Optional<UserEntity> dbUser= _userRepository.findById(userId);
		if(dbUser.isPresent()) {
			UserEntity existingUser = dbUser.get();
		    return existingUser;
		} else {
		    return null;
		}
	}

	public Page<UserEntity> findAll(Predicate predicate, Pageable pageable) {

		return _userRepository.findAll(predicate,pageable);
	}
	
	public UserEntity findByIdAndTenantId(Long id, Long tenantId) {
		return  _userRepository.findByIdAndTenantId(id, tenantId);
	}

	public UserEntity findByUserName(String userName) {
		return  _userRepository.findByUserName(userName.toLowerCase());
	}
	
	public UserEntity findByUserNameAndTenantId(String userName, Long tenantId) {
		return  _userRepository.findByUserNameAndTenantId(userName.toLowerCase(), tenantId);
	}
	
	public UserEntity findByUserNameAndTenantName(String userName, String tenantName) {
		return  _userRepository.findByUsernameAndTenantname(userName.toLowerCase(), tenantName);
	}
	
	public UserEntity findByEmailAddressAndTenantId(String emailAddress, Long tenantId) {
		return  _userRepository.findByEmailAddressAndTenantId(emailAddress.toLowerCase(), tenantId);
	}
	
	public UserEntity findByEmailAddress(String emailAddress) {
		return  _userRepository.findByEmailAddress(emailAddress.toLowerCase());
	}
	
	
}

