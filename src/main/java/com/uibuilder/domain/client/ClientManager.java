package com.uibuilder.domain.client;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.irepository.IClientRepository;
import com.uibuilder.domain.model.ClientEntity;

@Repository
public class ClientManager implements IClientManager {

	@Autowired
	IClientRepository clientRepo;
	
	@Override
	public ClientEntity findById(Integer clientId) {
		Optional<ClientEntity> clientDetails= clientRepo.findById(clientId);
		if(clientDetails.isPresent()) {
			ClientEntity existingClient = clientDetails.get();
		    return existingClient;
		} else {
		    return null;
		}
	}

	@Override
	public ClientEntity create(ClientEntity client) {
		return clientRepo.save(client);
	}

	@Override
	public ClientEntity findByEmail(String email) {
		ClientEntity getClientDetails = clientRepo.findByEmail(email);
		if(getClientDetails!=null) {
			return getClientDetails;
		}
		return null;
	}

	@Override
	public void delete(ClientEntity client) {
		clientRepo.delete(client);
	}

	@Override
	public ClientEntity update(ClientEntity client) {
		return clientRepo.save(client);
	}

	@Override
	public ClientEntity foundClientByEmailAndID(int clientID, String email) {
		ClientEntity getClientDetails = clientRepo.findByEmailAndId(email,clientID);
		if(getClientDetails!=null) {
			return getClientDetails;
		}
		return null;
	}
}
