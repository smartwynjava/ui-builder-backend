package com.uibuilder.domain.irepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uibuilder.domain.model.ProjectEntity;

public interface IProjectRepository extends JpaRepository<ProjectEntity, Integer> {

	Optional<ProjectEntity> findByNameAndClientId(String name, Integer clientID);

	List<ProjectEntity> findByClientId(Integer clientID);

	Optional<ProjectEntity> findByIdAndName(int projectId, String name);

}
