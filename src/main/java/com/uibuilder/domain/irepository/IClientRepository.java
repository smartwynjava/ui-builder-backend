package com.uibuilder.domain.irepository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uibuilder.domain.model.ClientEntity;

public interface IClientRepository extends JpaRepository<ClientEntity, Integer> {

	public ClientEntity findByEmail(String email);

	public ClientEntity findByEmailAndId(String email, int id);

}
