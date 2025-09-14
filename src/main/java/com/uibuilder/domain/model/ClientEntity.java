package com.uibuilder.domain.model;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "client_master")
public class ClientEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	private String email;

	private String password;

	private String country;

	private String status;

	private LocalDateTime createdAt;

	private LocalDateTime modifiedAt;

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "client")
	private List<ProjectEntity> project;

}
