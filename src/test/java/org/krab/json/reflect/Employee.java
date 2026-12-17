package org.krab.json.reflect;

import org.krab.json.JsonFactory;
import org.krab.json.JsonValue;
import org.krab.json.Jsonifiable;
import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.JsonRecord;
import org.krab.json.exception.JsonSchemaException;

@JsonRecord
public record Employee (
			@JsonField("person") Person person,
			@JsonField("recruitment_date") JsonifiableDate recruitmentDate,
			@JsonField("base_monthly_salary") int baseMonthlySalary
		) implements Jsonifiable {

	@Override
	public JsonValue toJson(JsonFactory factory) {
		return EmployeeBuilder.toJson(factory, this);
	}
	
	public static Employee fromJson(JsonValue value) throws JsonSchemaException {
		return new EmployeeBuilder().fromJson(value).build();
	}
}
