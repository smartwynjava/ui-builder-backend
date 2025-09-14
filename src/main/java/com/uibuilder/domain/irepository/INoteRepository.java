package com.uibuilder.domain.irepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uibuilder.domain.model.NoteEntity;

public interface INoteRepository extends JpaRepository<NoteEntity, Integer> {

	List<NoteEntity> findByPageId(Integer pageID);

	Optional<NoteEntity> findByPageIdAndNotes(Integer pageId, String name);

}
