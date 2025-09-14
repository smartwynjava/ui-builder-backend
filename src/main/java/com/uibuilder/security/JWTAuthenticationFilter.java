package com.uibuilder.security;

import com.uibuilder.domain.irepository.IJwtRepository;
import com.uibuilder.domain.irepository.IUserRepository;
import com.uibuilder.domain.model.JwtEntity;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import com.uibuilder.domain.model.UserEntity;
import com.uibuilder.domain.authorization.user.IUserManager;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.apache.http.auth.InvalidCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.ldap.userdetails.LdapUserDetailsImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

public class JWTAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

	public static final String SPRING_SECURITY_FORM_TENANT_NAME_KEY = "tenant";

	private SecurityUtils securityUtils;
	private Environment env;
	private IUserManager _userManager;
	private IJwtRepository jwtRepo;
	private IUserRepository userRepo;

	private AuthenticationManager authenticationManager;

	public JWTAuthenticationFilter(AuthenticationManager authenticationManager,ApplicationContext ctx) {
		this.authenticationManager = authenticationManager;
		this._userManager = ctx.getBean(IUserManager.class);
		this.jwtRepo = ctx.getBean(IJwtRepository.class);
		this.userRepo = ctx.getBean(IUserRepository.class);
		this.securityUtils = ctx.getBean(SecurityUtils.class);
		this.env = ctx.getBean(Environment.class);
	}


	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException {
		if (!request.getMethod().equals("POST")) {
			throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
		}
		try {

			LoginUserInput creds = new ObjectMapper()
					.readValue(request.getInputStream(), LoginUserInput.class);
			if(env.getProperty("fastCode.auth.method").equalsIgnoreCase("database")) {

				UserEntity ut = userRepo.findByUsernameAndTenantname(creds.getUserName(), creds.getTenant());
				if(ut != null && ut.getIsActive())
				{
					CustomAuthenticationToken authRequest = getAuthRequest(creds);

					//		        put in tenant context threadlocal
					//		        String tenant = authRequest.getTenant();
					//		        TenantContextHolder.setTenantId(tenant);
					setDetails(request, authRequest);
					return authenticationManager.authenticate(authRequest);
				}
				else
					throw new InvalidCredentialsException("Invalid Credentials");
			}
			else if(env.getProperty("fastCode.auth.method").equalsIgnoreCase("ldap")) {
				return authenticationManager.authenticate(
						new UsernamePasswordAuthenticationToken(creds.getUserName(),creds.getPassword(),new ArrayList<>()));
			}
			else return null;
		} catch (IOException | InvalidCredentialsException e) {
			throw new RuntimeException(e);
		}


	}

	/**
	 * @param request
	 * @return
	 */
	private CustomAuthenticationToken getAuthRequest(LoginUserInput creds) {
		return new CustomAuthenticationToken(creds.getUserName(), creds.getPassword(), creds.getTenant());
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request,
			HttpServletResponse res,
			FilterChain chain,
			Authentication auth) throws IOException, ServletException {

		Claims claims = Jwts.claims();
		Claims cookieClaims = Jwts.claims();

		String userName = "";
		String tenant ="";

		if (auth != null) {
			if(env.getProperty("fastCode.auth.method").equalsIgnoreCase("database")) {
				if(auth.getPrincipal() instanceof CustomUserDetails)
				{
					userName = ((User) auth.getPrincipal()).getUsername();
					tenant = ((CustomUserDetails) auth.getPrincipal()).getTenant();
					claims.setSubject(userName);
					cookieClaims.setSubject(userName);
					claims.put("tenant", tenant);

					claims.put("scopes", (auth.getAuthorities().stream().map(s -> s.toString()).collect(Collectors.toList())));
					UserEntity user = _userManager.findByUserName(userName);
					claims.put("id", user.getId());
					user.setLastLoginTime(new Date());
				}
			
			} 
			else if(env.getProperty("fastCode.auth.method").equalsIgnoreCase("ldap")) {
				if (auth.getPrincipal() instanceof LdapUserDetailsImpl) {
					userName = ((LdapUserDetailsImpl) auth.getPrincipal()).getUsername();
					claims.setSubject(userName);
					cookieClaims.setSubject(userName);
					List<String> permissionsList = new ArrayList<String>();

					UserEntity user = _userManager.findByUserName(userName);
					if (user == null) {
						throw new UsernameNotFoundException(userName);
					}

					List<String> permissions = securityUtils.getAllPermissionsFromUserAndRole(user);
					permissionsList.addAll(permissions);

					String[] groupsArray = new String[permissionsList.size()];
					List<GrantedAuthority> authorities = AuthorityUtils.createAuthorityList(permissionsList.toArray(groupsArray));
					claims.put("scopes", (authorities.stream().map(s -> s.toString()).collect(Collectors.toList())));
					claims.put("id", user.getId());
				} 
			}
		}
        
		Date expDate = new Date(System.currentTimeMillis() + SecurityConstants.EXPIRATION_TIME);
		Long time = SecurityConstants.EXPIRATION_TIME/1000;
		
		claims.setExpiration(expDate);
		cookieClaims.setExpiration(expDate);
		String authorizationToken = Jwts.builder()
				.setClaims(claims)
				.signWith(SignatureAlgorithm.HS512, SecurityConstants.SECRET.getBytes())
				.compact();
		
		String authenticationToken = Jwts.builder()
				.setClaims(cookieClaims)
				.signWith(SignatureAlgorithm.HS512, SecurityConstants.SECRET.getBytes())
				.compact();

		// Add the user and token to the JwtEntity table 
		JwtEntity jwt = new JwtEntity(); 
		jwt.setAuthorizationToken(SecurityConstants.TOKEN_PREFIX+ authorizationToken); 
		jwt.setUserName(userName); 
		jwt.setAuthenticationToken(SecurityConstants.TOKEN_PREFIX + authenticationToken);

		jwtRepo.save(jwt); 


		Cookie authenticationCookie =  new Cookie(SecurityConstants.HEADER_STRING_AUTHENTICATION, SecurityConstants.TOKEN_PREFIX + authenticationToken);
		authenticationCookie.setPath("/");
		authenticationCookie.setSecure(true);
		authenticationCookie.setHttpOnly(true);
		authenticationCookie.setMaxAge(time.intValue());
		
		res.setHeader("Access-Control-Allow-Credentials", "true");
		res.addCookie(authenticationCookie);

		res.addHeader(SecurityConstants.HEADER_STRING, SecurityConstants.TOKEN_PREFIX + authorizationToken);
		res.setContentType("application/json");

		PrintWriter out = res.getWriter();
		out.println("{");
		out.println("\"token\":" + "\"" + SecurityConstants.TOKEN_PREFIX + authorizationToken + "\"");

		out.println("}");
		out.close();

	}

	@Override
	protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
		logger.info("Authentication failed");
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType(MediaType.TEXT_PLAIN_VALUE);
		response.getWriter().print(authException.getLocalizedMessage());
		response.getWriter().flush();
	}

}