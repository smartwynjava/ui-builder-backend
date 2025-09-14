package com.uibuilder.security;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.uibuilder.domain.irepository.IUserRepository;
import com.uibuilder.domain.model.UserEntity;

@Service("userDetailsService")
public class CustomUserDetailsServiceImpl implements CustomUserDetailsService {

    @Autowired
    private IUserRepository userService;
    
    @Autowired
    private SecurityUtils securityUtils;

    @Override
    public UserDetails loadUserByUsernameAndTenantname(String username, String tenant)
            throws UsernameNotFoundException {
        if (StringUtils.isAnyBlank(username, tenant)) {
            throw new UsernameNotFoundException("Username and domain must be provided");
        }
        // Look for the user based on the username and tenant by accessing the
        // UserRepository via the UserService
        UserEntity user = userService.findByUsernameAndTenantname(username, tenant);

        if (user == null) {
            throw new UsernameNotFoundException(
                    String.format("Username not found for domain, "
                            + "username=%s, tenant=%s", username, tenant));
        }

    	List<String> permissions = securityUtils.getAllPermissionsFromUserAndRole(user);
    	String[] groupsArray = new String[permissions.size()];
       	List<GrantedAuthority> authorities = AuthorityUtils.createAuthorityList(permissions.toArray(groupsArray));

        CustomUserDetails customUserDetails = 
                new CustomUserDetails(user.getUserName().toLowerCase(), 
                        user.getPassword(), authorities, tenant);
        
        return customUserDetails;
    }
}