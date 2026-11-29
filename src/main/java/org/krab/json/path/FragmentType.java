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

import org.krab.json.*;

/// Type of the value fragment, i.e. what is given after the `::`.
/// 
/// Supported types are `number`, `string`, `boolean`, `null` and `*`,
/// matching any type.
/// 
/// @author krab5
/// @version 1.0
enum FragmentType {
	/// Matches any type
	ANY_TYPE,
	/// Matches numbers ([JsonNumber][org.krab.json.JsonNumber])
	NUMBER,
	/// Matches booleans ([JsonBoolean][org.krab.json.JsonBoolean])
	BOOLEAN,
	/// Matches strings ([JsonString][org.krab.json.JsonString])
	STRING,
	/// Matches null ([JsonNull][org.krab.json.JsonNull])
	NULL;
	
	
	/// Check the given JSON value against this fragment type.
	/// 
	/// @param value the JSON value to check
	/// @return true iff the given JSON value corresponds to this fragment
	///         type
	public boolean checkType(JsonValue value) {
		return (this == ANY_TYPE)
			|| (this == NUMBER && value instanceof JsonNumber)
			|| (this == BOOLEAN && value instanceof JsonBoolean)
			|| (this == STRING && value instanceof JsonString)
			|| (this == NULL && value instanceof JsonNull);
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return this.name().toLowerCase();
	}
	
	
	/// Transform a string into a fragment type value. Authorized strings
	/// are `string`, `number`, `boolean`, `null` and `*` (for the any type).
	/// Anything outside these 5 values will result in a [IllegalArgumentException]
	/// being thrown.
	/// 
	/// @param input string to be parsed
	/// @return corresponding fragment type
	/// @throws IllegalArgumentException thrown if the input does not conform to
	///         the authorized inputs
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
