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

import org.krab.json.JsonBoolean;
import org.krab.json.JsonValue;

/// Value matcher that matches a boolean value ([JsonBoolean][org.krab.json.JsonBoolean])
/// with a given literal (`true` or `false`).
/// 
/// @author krab5
/// @version 1.0
final class BooleanValueMatcher implements ValueMatcher {
	/// Expected value of the matcher
	private final boolean expected;
	
	/// Create a boolean value matcher from its expected value.
	/// 
	/// @param expected value to match against
	public BooleanValueMatcher(boolean expected) {
		this.expected = expected;
	}
	
	/// {@inheritDoc}
	/// 
	/// This matcher succeeds iff the input is a [JsonBoolean][org.krab.json.JsonBoolean]
	/// and its value is equal to this matcher's expected value.
	@Override
	public boolean matches(JsonValue value) {
		return value instanceof JsonBoolean bool && bool.getValue() == this.expected;
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return Boolean.toString(this.expected);
	}
	
	
	/// Construct a boolean value matcher from a string. The string is expected to
	/// be either `"true"` or `"false"`. In practice, if the input is anything
	/// but `"true"`, `false` will be taken.
	/// 
	/// @param input string to be parsed
	/// @return resulting boolean value matcher with the result of parsing the input
	///         as expected value
	public static BooleanValueMatcher fromString(String input) {
		return new BooleanValueMatcher(Boolean.parseBoolean(input));
	}

}
