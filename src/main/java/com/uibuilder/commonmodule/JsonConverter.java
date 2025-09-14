package com.uibuilder.commonmodule;

import javax.persistence.AttributeConverter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonConverter implements AttributeConverter<String, String> {

	private static final Logger log = LoggerFactory.getLogger(JsonConverter.class);
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public String convertToDatabaseColumn(String controlDescription) {
		String controlDescriptionJson = null;
		try {
			controlDescriptionJson = objectMapper.writeValueAsString(controlDescription);
		} catch (final JsonProcessingException e) {
			log.error("JSON writing error");
		}
		return controlDescriptionJson;
	}

	@Override
	public String convertToEntityAttribute(String controlDescriptionJson) {
		String controlDescription = null;
		controlDescription = objectMapper.convertValue(controlDescriptionJson, String.class);
		return controlDescription;
	}
}
