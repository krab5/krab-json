package org.krab.json.reflect;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.krab.json.Json;
import org.krab.json.JsonFactory;
import org.krab.json.JsonString;
import org.krab.json.JsonValue;
import org.krab.json.Jsonifiable;
import org.krab.json.annotation.JsonClass;
import org.krab.json.exception.JsonSchemaException;

@JsonClass
public class JsonifiableDate implements Jsonifiable {
	private LocalDateTime dateTime;
	
	public JsonifiableDate(LocalDateTime dateTime) {
		this.dateTime = dateTime;
	}
	
	@Override
	public JsonValue toJson(JsonFactory factory) {
		return factory.makeValue(dateTime.format(DateTimeFormatter.ISO_DATE_TIME));
	}
	
	public static JsonifiableDate fromJson(JsonValue value) throws JsonSchemaException {
		try {
			return new JsonifiableDate(LocalDateTime.parse(Json.valueAs(value, JsonString.class).getValue(),
					DateTimeFormatter.ISO_DATE_TIME));
		} catch (DateTimeParseException e) {
			throw new JsonSchemaException("the given JSON value cannot be parsed into a date", e);
		}
	}

}
