package com.uibuilder.application.page;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.validation.Valid;

import org.springframework.boot.configurationprocessor.json.JSONObject;

import com.uibuilder.application.page.dto.PageContent;
import com.uibuilder.application.page.dto.PageCreationInput;
import com.uibuilder.application.page.dto.PageCreationOutput;
import com.uibuilder.application.page.dto.PageDetailOutput;
import com.uibuilder.application.page.dto.PublishPageAndCreateFilesDto;
import com.uibuilder.application.page.dto.UpdatePageInput;
import com.uibuilder.application.page.dto.UpdatePageOutput;
import com.uibuilder.domain.model.Response;
import com.uibuilder.util.ReadMethodsResponse;
import com.uibuilder.util.SaveCssRequestDto;
import com.uibuilder.util.SaveMarkupRequestDto;

public interface IPageAppService {

	PageCreationOutput foundPageByProjectIDAndName(Integer projectId, String name);

	PageCreationOutput create(PageCreationInput page);

	PageCreationOutput findByPageId(int pageId);

	void delete(int pageId);

	List<PageDetailOutput> getPageListByProjectId(int projectId);

	UpdatePageOutput update(int pageId, @Valid UpdatePageInput page);

	void writeContentInFile(PageContent pageContent);

	Map<String, Object> publishHtmlCssTs(List<PublishPageAndCreateFilesDto> arrayOfObject, String path);

	String returnMethodNames(String functionString);

	Response<String> saveScriptString(String pageId, String scriptString);

	Response<String> getScriptString(String pageId);

	Response<Set<Map<String, Object>>> getServiceFile(String dirPath);

	Response<Set<ReadMethodsResponse>> getMethodsFromServiceFile(String serviceFileDirectoryPath);

	Response<String> saveMarkupCss(SaveCssRequestDto saveMarkupCssRequestDto);

	Response<String> saveMarkup(SaveMarkupRequestDto markupRequestDto);

	Response<String> getCssString(String pageId);

	Response<String> getMarkupString(String pageId);

}
