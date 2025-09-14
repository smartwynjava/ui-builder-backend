package com.uibuilder.application.client;

import java.time.LocalDateTime;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.uibuilder.application.client.dto.ClientCreationInput;
import com.uibuilder.application.client.dto.ClientCreationOutput;
import com.uibuilder.application.client.dto.FindClientByIdOutput;
import com.uibuilder.application.client.dto.UpdateClientInput;
import com.uibuilder.application.client.dto.UpdateClientOutput;
import com.uibuilder.domain.client.IClientManager;
import com.uibuilder.domain.model.ClientEntity;

@Service
@Validated
public class ClientAppService implements IClientAppService {

	@Autowired
	IClientManager clientManager;

	@Autowired
	ModelMapper mapper;

	@Autowired
	PasswordEncoder passwordEncoder;
	
	@Value("${ProjectFolder.url}")
	private String projectFolderUrl;
	

	@Transactional(propagation = Propagation.REQUIRED)
	public ClientCreationOutput create(ClientCreationInput clientDto) {
		ClientEntity client = mapper.map(clientDto, ClientEntity.class);
		client.setPassword(passwordEncoder.encode(clientDto.getPassword()));
		client.setCreatedAt(LocalDateTime.now());
		ClientEntity createdClient = clientManager.create(client);
		
//		boolean checkClientDir = new File(projectFolderUrl+File.separator+createdClient.getId()+"-"+createdClient.getName()).exists();
//		
//		if(!checkClientDir) {
//			new File(projectFolderUrl+File.separator+createdClient.getId()+"-"+createdClient.getName()).mkdir();
//		}
		
		return mapper.map(createdClient, ClientCreationOutput.class);
		
	}
	
	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(int clientID) {
		ClientEntity existingClient = clientManager.findById(clientID) ; 
		clientManager.delete(existingClient);
	}
	
	@Transactional(propagation = Propagation.REQUIRED)
	public UpdateClientOutput update(int  clientID, UpdateClientInput input) {
		ClientEntity client = mapper.map(input, ClientEntity.class);
		ClientEntity existingClient = clientManager.findById(clientID) ; 
		client.setId(clientID);
		client.setPassword(existingClient.getPassword());
		client.setCreatedAt(existingClient.getCreatedAt());
		client.setModifiedAt(LocalDateTime.now());
		ClientEntity updatedClient = clientManager.update(client);
		return mapper.map(updatedClient, UpdateClientOutput.class);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public ClientCreationOutput foundClientByEmail(String email) {
		ClientEntity getClient = clientManager.findByEmail(email);
		if (getClient == null) {
			return null;
		} else {
			return mapper.map(getClient, ClientCreationOutput.class);
		}

	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindClientByIdOutput findById(int clientID) {
		ClientEntity getClient = clientManager.findById(clientID);
		if (getClient == null) {
			return null ; 
		}else {
			return mapper.map(getClient, FindClientByIdOutput.class);
		}
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public FindClientByIdOutput foundClientByEmailAndID(int clientID, String email) {
		ClientEntity getClient = clientManager.foundClientByEmailAndID(clientID,email);
		if (getClient == null) {
			return null;
		} else {
			return mapper.map(getClient, FindClientByIdOutput.class);
		}
	}

}
