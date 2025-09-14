package com.uibuilder.domain.client;

import com.uibuilder.domain.model.ClientEntity;

public interface IClientManager{

	ClientEntity findById(Integer clientId);
	
	ClientEntity create(ClientEntity client);

	ClientEntity findByEmail(String email);

	void delete(ClientEntity client);

	ClientEntity update(ClientEntity client);

	ClientEntity foundClientByEmailAndID(int clientID, String email);

	
}
