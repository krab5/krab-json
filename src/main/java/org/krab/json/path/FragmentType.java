package org.krab.json.path;

import org.krab.json.*;

enum FragmentType {
	ANY_TYPE, NUMBER, BOOLEAN, STRING, NULL;
	
	public boolean checkType(JsonValue value) {
		return (this == ANY_TYPE)
			|| (this == NUMBER && value instanceof JsonNumber)
			|| (this == BOOLEAN && value instanceof JsonBoolean)
			|| (this == STRING && value instanceof JsonString)
			|| (this == NULL && value instanceof JsonNull);
	}
	
	@Override
	public String toString() {
		return this.name().toLowerCase();
	}
	
	public static FragmentType fromString(String input) {
		return switch (input) {
			case "string": yield STRING;
			case "number": yield NUMBER;
			case "boolean": yield BOOLEAN;
			case "null": yield NULL;
			case "*": yield ANY_TYPE;
			default: throw new IllegalArgumentException("unrecognized type " + input);
		};
	}
}
