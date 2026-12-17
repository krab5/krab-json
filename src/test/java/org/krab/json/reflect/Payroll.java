package org.krab.json.reflect;

import java.util.List;
import java.util.Optional;

import org.krab.json.JsonFactory;
import org.krab.json.JsonValue;
import org.krab.json.Jsonifiable;
import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.JsonRecord;
import org.krab.json.exception.JsonSchemaException;

@JsonRecord
public record Payroll (
			@JsonField("payroll_lines") List<PayrollLine> payrollLines,
			@JsonField("budget_lines") List<String> budgetLines,
			@JsonField("extra_budget_lines") Optional<List<String>> extraBudgetLines
		) implements Jsonifiable {

	@Override
	public JsonValue toJson(JsonFactory factory) {
		return PayrollBuilder.toJson(factory, this);
	}
	
	public static Payroll fromJson(JsonValue value) throws JsonSchemaException {
		return new PayrollBuilder().fromJson(value).build();
	}
}
