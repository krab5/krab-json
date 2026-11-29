/* krab-json - Krab's lightweight JSON library
 * Copyright (C) 2026 krab5
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */
package org.krab.json.path;

import org.krab.json.JsonValue;

/// Specifies a value matcher, used in value fragments to match values.
/// String value matchers are also used for matching keys in objects.
/// 
/// @author krab5
/// @version 1.0
sealed interface ValueMatcher permits AnyValueMatcher, BooleanValueMatcher,
		StringValueMatcher, NumberValueMatcher, NullValueMatcher {
	
	/// Tests if the given JSON value matches this matcher.
	/// 
	/// @param value value to match
	/// @return true iff the value matches the matcher
	boolean matches(JsonValue value);
	
	
	/// Create a matcher from a given string and expected type. The value
	/// matcher is determined as such:
	///  - a `[` or a digit or caret (`-`) indicates a [NumberValueMatcher]
	///  - a single/double quote or bang indicates a [StringValueMatcher]
	///  - a `true` or `false` literal indicates a [BooleanValueMatcher]
	///  - a `null` literal indicates a [NullValueMatcher]
	///  - the special `*` character indicates an [AnyValueMatcher]
	/// 
	/// The given expected type must match the type of value matcher guessed
	/// by the method, except for the any value matcher.
	/// 
	/// @param input the input to turn into a matcher
	/// @param expectedType the type of the value that should be matched
	/// @return the value matcher corresponding to the input
	/// @throws IllegalArgumentException thrown when the input is ill-formed or
	///      describes a matcher that does not correspond to the expected tybe
	public static ValueMatcher fromString(String input, FragmentType expectedType) {
		if (input.startsWith("[")) {
			if (expectedType != FragmentType.NUMBER && expectedType != FragmentType.ANY_TYPE)
				throw new IllegalArgumentException("unexpected number value matcher");
			return NumberValueMatcher.fromString(input);
		} else if (input.startsWith("'") || input.startsWith("\"") || input.startsWith("" + RegexStringValueMatcher.BEGIN_REGEX)) {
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
