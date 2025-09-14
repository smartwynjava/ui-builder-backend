//package com.uibuilder.application.authorization;
//
//import java.util.ArrayList;
//
//import org.modelmapper.ModelMapper;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//
//import com.uibuilder.application.client.dto.ClientCreationOutput;
//import com.uibuilder.domain.irepository.IClientRepository;
//import com.uibuilder.domain.model.ClientEntity;
//
//@Service
//public class CustomUserDetailsService implements UserDetailsService {
//
//	@Autowired
//	IClientRepository clientRepo;
//
//	@Autowired
//	ModelMapper mapper;
//
//	@Override
//	public UserDetails loadUserByUsername(String email) {
//		ClientEntity client = clientRepo.findByEmail(email);
//		if (client == null) {
//			throw new UsernameNotFoundException("User not found with email " + email);
//		}
//		return new org.springframework.security.core.userdetails.User(client.getEmail(), client.getPassword(),
//				new ArrayList<>());
//	}
//
//	public ClientCreationOutput loadUserByEmail(String email) {
//		ClientEntity client = clientRepo.findByEmail(email);
//		if (client == null) {
//			throw new UsernameNotFoundException("User not found with email " + email);
//		}
//		return mapper.map(client, ClientCreationOutput.class);
//	}
//
//}