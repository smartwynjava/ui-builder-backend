package com.uibuilder.restcontrollers;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uibuilder.application.client.IClientAppService;
import com.uibuilder.application.client.dto.ClientCreationInput;
import com.uibuilder.application.client.dto.ClientCreationOutput;
import com.uibuilder.application.client.dto.FindClientByIdOutput;
import com.uibuilder.application.client.dto.UpdateClientInput;
import com.uibuilder.application.client.dto.UpdateClientOutput;

@RestController
@RequestMapping("/client")
public class ClientController {

	@Autowired
	IClientAppService clientAppService;
	
	private static final Logger log = LoggerFactory.getLogger(ClientController.class);

	@PostMapping("/")
	public ResponseEntity<ClientCreationOutput> create(@RequestBody ClientCreationInput client) {
		ClientCreationOutput foundClient = clientAppService.foundClientByEmail(client.getEmail());
		if (foundClient != null) {
			log.error("email already exist =%s", client.getEmail());
			throw new EntityExistsException(String.format("email already exist =%s ", client.getEmail()));
		}
		ClientCreationOutput output = clientAppService.create(client);
		return new ResponseEntity<>(output, HttpStatus.OK);
	}

	@DeleteMapping(value = "/{id}")
	public ResponseEntity<String> delete(@PathVariable String id) {
		FindClientByIdOutput output = clientAppService.findById(Integer.parseInt(id));
		if (output == null) {
			log.error("User doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("User doesn't exist with a id =%s ", id));
		}
		clientAppService.delete(Integer.parseInt(id));
		return new ResponseEntity<>("removed successfully", HttpStatus.OK);
	}
	
	@PutMapping(value = "/{id}")
	public ResponseEntity<UpdateClientOutput> update(@PathVariable String id, @RequestBody @Valid UpdateClientInput updateClient) {
		FindClientByIdOutput getClientDetails = clientAppService.foundClientByEmailAndID(Integer.parseInt(id),updateClient.getEmail());
		if (getClientDetails == null) {
			log.error("Unable to update. Client not found with id =%s "+updateClient.getEmail(), updateClient.getEmail());
			throw new EntityNotFoundException(String.format("Unable to update. Client not found with id =%s ", updateClient.getEmail()));
		}
	    return new ResponseEntity<>(clientAppService.update(Integer.parseInt(id),updateClient), HttpStatus.OK);
	}

}
