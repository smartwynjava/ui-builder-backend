package com.uibuilder.application.keycloak;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.Response;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.util.JsonSerialization;

@Service
public class KeycloakService {
	@Value("${keycloak.auth-server-url}")
    private String serverUrl;
	
	@Value("${keycloak.realm}")
    private String realm;
	
	@Value("${keycloak.resource}")
    private String clientId;
	
	@Value("${keycloak.credentials.secret}")
    private String clientSecret;
	
    public Keycloak getKeycloakClient() {
        return Keycloak.getInstance(serverUrl, realm, "admin", "secret12", clientId, clientSecret);
    }
    
    private UsersResource getUsersResource() {
    	UsersResource usre = getKeycloakClient().realm(realm).users();
    	return usre;
    }

    private UserResource getUserResource(String userId) {
    	return getKeycloakClient().realm(realm).users().get(userId);
    }
    
    public Response createUser(UserRepresentation userRepresentation) {
    	try {
        	UsersResource usersResource = getUsersResource();
    		Response res = usersResource.create(userRepresentation);
    		
    		return res;
          } catch (BadRequestException e) {
        	    handleClientErrorException(e);
        	} catch (Exception e) {
        	    Throwable cause = e.getCause();
        	    if (cause instanceof BadRequestException) {
        	        handleClientErrorException((BadRequestException) cause);
        	    } else {
        	        e.printStackTrace();
        	    }
        	}
    	return null;
    }
    
    public UserRepresentation getUser(String userId) {
    	UserResource userResource = getUserResource(userId);
    	return userResource.toRepresentation();
    }

    public void updateUser(UserRepresentation userRepresentation, String userId) {
    	UserResource userResource = getUserResource(userId);
    	userResource.update(userRepresentation);
    }
    
    public boolean updatePassword(String userId, String password) {
      try {
    	UserResource userResource = getUserResource(userId);
        CredentialRepresentation cr = getCredentials(password, false).get(0);
        userResource.resetPassword(cr);
        return true;
      } catch (Exception e) {
        e.printStackTrace();
      }
      return false;
    }

    public boolean updateUser(UserRepresentation user) {
      String userId = user.getId();
      UserRepresentation existingUser = null;
      UserResource userResource = null;
      try {
        userResource = getUserResource(userId);
        existingUser = userResource.toRepresentation();
      } catch (BadRequestException e) {
    	    handleClientErrorException(e);
    	} catch (Exception e) {
    	    Throwable cause = e.getCause();
    	    if (cause instanceof BadRequestException) {
    	        handleClientErrorException((BadRequestException) cause);
    	    } else {
    	        e.printStackTrace();
    	    }
    	}

      if (!existingUser.getEmail().equalsIgnoreCase(user.getEmail())) {
        
        user.setEmailVerified(false);

        Map<String, List<String>> map = existingUser.getAttributes();
        List<String> list = new ArrayList<>();
        list.add("false");
        if (map == null) {
          map = new HashMap<>();
        }
        map.put("emailVerifiedUpdated", list);
        user.setAttributes(map);
      }

      try {
          userResource.update(user);
      } catch (Exception e) {
        e.printStackTrace();
        return false;
      }
      return true;
    }

    private static void handleClientErrorException(BadRequestException e) {
        e.printStackTrace();
        Response response = e.getResponse();
        try {
            System.out.println("status: " + response.getStatus());
            System.out.println("reason: " + response.getStatusInfo().getReasonPhrase());
            Map error = JsonSerialization.readValue((ByteArrayInputStream) response.getEntity(), Map.class);
            System.out.println("error: " + error.get("error"));
            System.out.println("error_description: " + error.get("error_description"));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    
    public void setUserStatus(String userId, boolean status) {
      try {
        UserResource userResource = getUserResource(userId);
        UserRepresentation user = userResource.toRepresentation();
        user.setEnabled(status);
    	userResource.update(user);
      } catch (Exception e) {
    	  e.printStackTrace();
      }
    }
    
    public Response deleteUser(String userId) {
    	UsersResource usersResource = getUsersResource();
    	return usersResource.delete(userId);
    }
    
    public List<CredentialRepresentation> getCredentials(String password, boolean temporary) {
        List<CredentialRepresentation> credentials = new ArrayList<>();
        CredentialRepresentation passwordRep = new CredentialRepresentation();
        passwordRep.setType(CredentialRepresentation.PASSWORD);
        passwordRep.setValue(password);
        passwordRep.setTemporary(temporary);
        credentials.add(passwordRep);
        return credentials;
    }
    
    public void setPassword(String userId, String password) {
    	UserResource userResource = getUserResource(userId);
    	userResource.resetPassword(getCredentials(password, false).get(0));
    }
    
    public void sendVerificationEmail(String userId) {
    	UserResource userResource = getUserResource(userId);
    	userResource.sendVerifyEmail();
    }
    
    public boolean checkIfPasswordMatches(String username, String password) {
    	Keycloak kc = Keycloak.getInstance(serverUrl, realm, username, password, clientId, clientSecret);
    	if (kc.tokenManager().getAccessToken() != null) {
    		return true;
    	}
    	return false;
    }
}
