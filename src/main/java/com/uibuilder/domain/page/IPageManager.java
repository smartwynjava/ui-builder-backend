package com.uibuilder.domain.page;

import java.security.cert.PKIXRevocationChecker.Option;
import java.util.List;
import java.util.Optional;

import com.uibuilder.domain.model.PageEntity;

public interface IPageManager {

	PageEntity foundPageByProjectIdAndName(Integer projectId, String name);

	PageEntity create(PageEntity page);

	PageEntity findByPageId(int pageId);

	void delete(PageEntity page);

	List<PageEntity> getPageListByProjectId(int projectId);

	PageEntity update(PageEntity page);

	Optional<PageEntity> findScriptString(String pageId);

	Optional<PageEntity> findCssString(String pageId);

	Optional<PageEntity> findMarkupString(String pageId);

}
