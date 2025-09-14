package com.uibuilder.application.client;

import com.uibuilder.application.client.dto.ClientCreationInput;
import com.uibuilder.application.client.dto.ClientCreationOutput;
import com.uibuilder.application.client.dto.FindClientByIdOutput;
import com.uibuilder.application.client.dto.UpdateClientInput;
import com.uibuilder.application.client.dto.UpdateClientOutput;

public interface IClientAppService {
	
	ClientCreationOutput create(ClientCreationInput client);

	ClientCreationOutput foundClientByEmail(String email);

	FindClientByIdOutput findById(int clientID);

	void delete(int clientID);

	UpdateClientOutput update(int clientID, UpdateClientInput client);

	FindClientByIdOutput foundClientByEmailAndID(int clientID, String email);

}
