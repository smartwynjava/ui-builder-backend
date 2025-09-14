//package com.uibuilder.restcontrollers;
//
//import javax.persistence.EntityExistsException;
//import javax.persistence.EntityNotFoundException;
//import javax.validation.Valid;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.authentication.DisabledException;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.uibuilder.application.authorization.CustomUserDetailsService;
//import com.uibuilder.application.authorization.dto.LoginDto;
//import com.uibuilder.application.client.IClientAppService;
//import com.uibuilder.application.client.dto.ClientCreationInput;
//import com.uibuilder.application.client.dto.ClientCreationOutput;
//
//@RestController
//@RequestMapping("/")
//public class LoginController {
//
//	@Autowired
//	AuthenticationManager authenticationManager;
//
//	@Autowired
//	CustomUserDetailsService userDetailsService;
//
//	@Autowired
//	IClientAppService clientAppService;
//
//	private static final Logger log = LoggerFactory.getLogger(LoginController.class);
//
//	@PostMapping("login")
//	public ResponseEntity<ClientCreationOutput> login(@RequestBody @Valid LoginDto authenticationRequest)
//			throws Exception {
//
//		authenticate(authenticationRequest.getEmail(), authenticationRequest.getPassword());
//
//		final UserDetails userDetails = userDetailsService.loadUserByUsername(authenticationRequest.getEmail());
//
//		ClientCreationOutput output = userDetailsService.loadUserByEmail(userDetails.getUsername());
//		if (output == null) {
//			log.error("login failed for email =%s ", authenticationRequest.getEmail());
//			throw new EntityNotFoundException(
//					String.format("login failed for email =%s ", authenticationRequest.getEmail()));
//		} else {
//			return new ResponseEntity<>(output, HttpStatus.OK);
//		}
//
//	}
//
//	private void authenticate(String username, String password) throws Exception{
//		try {
//			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
//		} catch (DisabledException e) {
//			throw new Exception("USER_DISABLED", e);
//		} catch (BadCredentialsException e) {
//			throw new Exception("INVALID_CREDENTIALS", e);
//		}
//	}
//
//	@PostMapping("signup")
//	public ResponseEntity<ClientCreationOutput> signupNewUser(@RequestBody ClientCreationInput client) {
//
//		ClientCreationOutput foundClient = clientAppService.foundClientByEmail(client.getEmail());
//		if (foundClient != null) {
//			log.error("email already exist =%s", client.getEmail());
//			throw new EntityExistsException(String.format("email already exist =%s ", client.getEmail()));
//		}
//		ClientCreationOutput output = clientAppService.create(client);
//		return new ResponseEntity<>(output, HttpStatus.OK);
//	}
//
//}
