package org.krab.json.reflect;

import java.util.Optional;

import org.krab.json.JsonFactory;
import org.krab.json.JsonValue;
import org.krab.json.Jsonifiable;
import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.JsonRecord;
import org.krab.json.exception.JsonSchemaException;

@JsonRecord
public record PayrollLine (
			@JsonField("employee") Employee employee,
			@JsonField("base") Integer base,
			@JsonField("bonus") Optional<Integer> bonus
		) implements Jsonifiable {

	@Override
	public JsonValue toJson(JsonFactory factory) {
		return PayrollLineBuilder.toJson(factory, this);
	}
	
	public static PayrollLine fromJson(JsonValue value) throws JsonSchemaException {
		return new PayrollLineBuilder().fromJson(value).build();
	}
}
