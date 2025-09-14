package com.uibuilder.domain.irepository; 
 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.model.JwtEntity;
 
@Repository
public interface IJwtRepository extends JpaRepository<JwtEntity, Long> { 

    JwtEntity findByAuthorizationTokenAndAuthenticationToken(String authorizationToken, String authenticationToken); 
    
    JwtEntity findByAuthorizationToken(String authorizationToken);

    JwtEntity findByUserName(String username);
} 