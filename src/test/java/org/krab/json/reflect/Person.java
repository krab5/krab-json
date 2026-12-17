package org.krab.json.reflect;

import java.util.Optional;

import org.krab.json.JsonFactory;
import org.krab.json.JsonValue;
import org.krab.json.Jsonifiable;
import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.JsonRecord;
import org.krab.json.exception.JsonSchemaException;

@JsonRecord
public record Person (
			@JsonField("first_name") String firstName,
			@JsonField("last_name") String lastName,
			@JsonField("gender") Optional<Gender> gender
		) implements Jsonifiable {

	@Override
	public JsonValue toJson(JsonFactory factory) {
		return PersonBuilder.toJson(factory, this);
	}
	
	public static Person fromJson(JsonValue value) throws JsonSchemaException {
		return new PersonBuilder().fromJson(value).build();
	}
}
