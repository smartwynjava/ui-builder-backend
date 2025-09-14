package com.uibuilder.security;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.Cookie;

import org.keycloak.KeycloakPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import com.uibuilder.domain.model.RolepermissionEntity;
import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.model.UserpermissionEntity;
import com.uibuilder.domain.model.UserroleEntity;
import com.uibuilder.domain.organization.IOrganizationManager;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import com.uibuilder.domain.authorization.user.IUserManager;
import com.uibuilder.domain.irepository.IJwtRepository;
import com.uibuilder.domain.model.JwtEntity;
import com.uibuilder.domain.model.RoleEntity;

@Component
public class SecurityUtils {

	@Autowired
	private IJwtRepository jwtRepo;
	
	@Autowired
	private IUserManager _userMgr;
	
	@Autowired
	private IOrganizationManager _organizationManager;
	
	public List<String> getAllPermissionsFromRole(RoleEntity role)
    {
    	List<String> permissions = new ArrayList<>();
    	
    	Set<RolepermissionEntity> srp= role.getRolepermissionSet();
    	for (RolepermissionEntity item : srp) {
			permissions.add(item.getPermission().getName());
        }
    	
    	return permissions;
    	
    }
	
    public List<String> getAllPermissionsFromUserAndRole(UserEntity user) {

		List<String> permissions = new ArrayList<>();
        Set<UserroleEntity> ure = user.getUserroleSet();
        Iterator rIterator = ure.iterator();
		while (rIterator.hasNext()) {
            UserroleEntity re = (UserroleEntity) rIterator.next();
            Set<RolepermissionEntity> srp= re.getRole().getRolepermissionSet();
            for (RolepermissionEntity item : srp) {
				permissions.add(item.getPermission().getName());
            }
		}
		
		Set<UserpermissionEntity> spe = user.getUserpermissionSet();
        Iterator pIterator = spe.iterator();
		while (pIterator.hasNext()) {
            UserpermissionEntity pe = (UserpermissionEntity) pIterator.next();
            
            if(permissions.contains(pe.getPermission().getName()) && (pe.getRevoked() != null && pe.getRevoked()))
            {
            	permissions.remove(pe.getPermission().getName());
            }
            if(!permissions.contains(pe.getPermission().getName()) && (pe.getRevoked()==null || !pe.getRevoked()))
            {
            	permissions.add(pe.getPermission().getName());
			
            }
         
		}
		
		return permissions
				.stream()
				.distinct()
				.collect(Collectors.toList());
	}
    
    public static Optional<String> getCurrentUserLogin() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        securityContext.getAuthentication().getAuthorities();
        return Optional.ofNullable(securityContext.getAuthentication())
            .map(authentication -> {
                if (authentication.getPrincipal() instanceof UserDetails) {
                    UserDetails springSecurityUser = (UserDetails) authentication.getPrincipal();
                    return springSecurityUser.getUsername();
                } else if (authentication.getPrincipal() instanceof String) {
                    return (String) authentication.getPrincipal();
                } else if (authentication.getPrincipal() instanceof KeycloakPrincipal) {
                	KeycloakPrincipal kp = (KeycloakPrincipal) authentication.getPrincipal();
                	return kp.getName();
                }
                return null;
            });
    }
    
    public String getTokenFromCookies(Cookie[] cookies)
    {
    	if(cookies !=null) {
    	for(Cookie c : cookies)
		{
			if(c.getName().equals(SecurityConstants.HEADER_STRING_AUTHENTICATION)) {
				return c.getValue();
			}
		}
    	}
    	
    	return null;
    }
    
    public Boolean checkPermission(String permission)
	{
    	SecurityContext securityContext = SecurityContextHolder.getContext();
    	Authentication auth = securityContext.getAuthentication();
        return auth.getAuthorities().contains(new SimpleGrantedAuthority(permission));

	}
    
    public String getAuthorizationToken() {
    	
    	String userName = getCurrentUserLogin().orElse(null);
    	
    	if(userName == null) {
    		return null;
    	}
    	UserEntity user = _userMgr.findByUserName(userName);
		if (user == null) {
			return null;
		}
    	
		Claims claims = Jwts.claims();
		List<GrantedAuthority> authorities;
		List<String> permissionsList = new ArrayList<String>();
    	
    	JwtEntity jwt = jwtRepo.findByUserName(userName);
		String tenant = "admin";

		if (jwt != null) {
			return jwt.getAuthorizationToken();
		} else {
			List<String> permissions = getAllPermissionsFromUserAndRole(user);
			permissionsList.addAll(permissions);

			String[] groupsArray = new String[permissionsList.size()];
			authorities = AuthorityUtils.createAuthorityList(permissionsList.toArray(groupsArray));
			claims.put("scopes", (authorities.stream().map(s -> s.toString()).collect(Collectors.toList())));
			claims.put("id", user.getId());
			claims.put("tenant", tenant);
			claims.put("subject", userName);
			
			String token = SecurityConstants.TOKEN_PREFIX +  Jwts.builder()
					.setClaims(claims)
					.signWith(SignatureAlgorithm.HS512, SecurityConstants.SECRET.getBytes())
					.compact();
			
			jwt = new JwtEntity(); 
			jwt.setAuthorizationToken(token); 
			jwt.setAuthenticationToken(token); 
			jwt.setUserName(userName);
			jwt.setOrganization(_organizationManager.findByName(tenant));

			jwtRepo.save(jwt);
			return token;
		}
    }
  
}
