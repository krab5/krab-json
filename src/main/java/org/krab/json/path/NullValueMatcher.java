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

import org.krab.json.JsonNull;
import org.krab.json.JsonValue;

/// The value matcher that matches `null`.
/// 
/// @author krab5
/// @version 1.0
final class NullValueMatcher implements ValueMatcher {
	
	/// Constructor.
	public NullValueMatcher() {}

	/// {@inheritDoc}
	/// 
	/// Every null values are equal, so the matcher only returns
	/// a type comparison with [JsonNull][org.krab.json.JsonNull].
	@Override
	public boolean matches(JsonValue value) {
		return value instanceof JsonNull;
	}

	/// {@inheritDoc}
	@Override
	public String toString() {
		return "null";
	}
	
	
	/// Make a null value matcher from the given string input,
	/// which should be equal to `"null"`.
	/// 
	/// @param input string to be parsed
	/// @return the created instance
	public static NullValueMatcher fromString(String input) {
		if ("null".equals(input))
			return new NullValueMatcher();
		else
			throw new IllegalArgumentException("'null' was expected here");
	}
}
