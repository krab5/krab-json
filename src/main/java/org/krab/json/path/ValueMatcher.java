package org.krab.json.path;

import org.krab.json.JsonValue;

sealed interface ValueMatcher permits AnyValueMatcher, BooleanValueMatcher,
		StringValueMatcher, NumberValueMatcher, NullValueMatcher {
	boolean matches(JsonValue value);
	
	public static ValueMatcher fromString(String input, FragmentType expectedType) {
		if (input.startsWith("[")) {
			if (expectedType != FragmentType.NUMBER && expectedType != FragmentType.ANY_TYPE)
				throw new IllegalArgumentException("unexpected number value matcher");
			return NumberValueMatcher.fromString(input);
		} else if (input.startsWith("'") || input.startsWith("\"") || input.startsWith("!")) {
			if (expectedType != FragmentType.STRING && expectedType != FragmentType.ANY_TYPE)
				throw new IllegalArgumentException("unexpected string value matcher");
			return StringValueMatcher.fromString(input, true);
		} else if (input.equals("true") || input.equals("false")) {
			if (expectedType != FragmentType.BOOLEAN && expectedType != FragmentType.ANY_TYPE)
				throw new IllegalArgumentException("unexpected boolean value matcher");
			return BooleanValueMatcher.fromString(input);
		} else if (input.equals("null")) {
			return NullValueMatcher.fromString(input);
		} else if (Character.isDigit(input.charAt(0)) || input.charAt(0) == '-') {
			return NumberValueMatcher.fromString(input);
		} else if (input.equals("*")) {
			return new AnyValueMatcher(expectedType);
		} else {
			throw new IllegalArgumentException("value '" + input + "' is ill-formed");
		}
	}
}
