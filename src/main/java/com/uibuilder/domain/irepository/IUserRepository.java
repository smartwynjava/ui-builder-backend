package com.uibuilder.domain.irepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import com.uibuilder.domain.model.UserEntity;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserRepository extends JpaRepository<UserEntity, Long>,QuerydslPredicateExecutor<UserEntity> {

    @Query("select u from UserEntity u where u.userName = ?1")
    UserEntity findByUserName(String value);
    
    @Query("select u from UserEntity u where u.id = ?1 and u.organization.id =?2")
    UserEntity findByIdAndTenantId(Long id, Long tenantId);
    
    @Query("select u from UserEntity u where u.emailAddress = ?1")
    UserEntity findByEmailAddress(String emailAddress);
    
    @Query("select u from UserEntity u where u.emailAddress = ?1 and u.organization.id =?2")
    UserEntity findByEmailAddressAndTenantId(String emailAddress, Long tenantId);
   
    @Query("select p from UserEntity p where p.userName = :userName and p.organization.id = :tenantId")
    UserEntity findByUserNameAndTenantId(@Param("userName") String userName, @Param("tenantId") Long tenantId);

    @Query("select p from UserEntity p where p.userName = :userName and p.organization.name = :tenantName")
    UserEntity findByUsernameAndTenantname(@Param("userName") String userName, @Param("tenantName") String tenantName);

}
