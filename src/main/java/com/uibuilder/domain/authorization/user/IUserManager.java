package com.uibuilder.domain.authorization.user;

import com.uibuilder.domain.model.UserEntity;
import com.querydsl.core.types.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IUserManager {
    // CRUD Operations
    public UserEntity create(UserEntity user);

    public void delete(UserEntity user);

    public UserEntity update(UserEntity user);

    public UserEntity findByIdAndTenantId(Long id, Long tenantId);
    
    public UserEntity findById(Long id);
    
    public UserEntity findByUserName(String userName);
    
    public UserEntity findByUserNameAndTenantId(String userName, Long tenantId);
    
    public UserEntity findByUserNameAndTenantName(String userName, String tenantName);
    
    public UserEntity findByEmailAddressAndTenantId(String emailAddress, Long tenantId);
  
    public UserEntity findByEmailAddress(String emailAddress);
    
    public Page<UserEntity> findAll(Predicate predicate, Pageable pageable);
  
}


