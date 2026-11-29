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

import java.util.Collection;

import org.krab.json.JsonValue;

/// Specifies what a _path fragment_ is. As per the specification sketched
/// in the [package's description][org.krab.json.path], a path fragment is
/// either an _array_, an _object_ or a _value_ path fragment. Which fragment
/// is a string is determined using the first character rule: `=` starts
/// value fragments, `[` starts array fragments, anything else is thus an
/// object fragment.
/// 
/// @author krab5
/// @version 1.0
sealed interface PathFragment permits ArrayPathFragment, ObjectPathFragment, 
		ValuePathFragment {
	
	/// Matches a value, returning the collection of what was matched. For
	/// objects, return values mapped to matched keys; for array, return the values
	/// at given indices; for values, return the value if it matches the fragment.
	/// 
	/// @param value the value to match
	/// @return the set of values resulting from matching the fragment
	Collection<? extends JsonValue> matches(JsonValue value);
	@Override String toString();
	
	
	/// Create a path fragment for its string specification (without the `/`).
	/// 
	/// @param input string fragment to be parsed
	/// @return newly created path fragment
	/// @throws IllegalArgumentException if the fragment is ill-formed
	public static PathFragment fromString(String input) {
		if (input.startsWith("=") || input.startsWith("::")) { // value
			return ValuePathFragment.fromString(input);
		} else if (input.startsWith("[")) { // array
			return ArrayPathFragment.fromString(input);
		} else {
			return ObjectPathFragment.fromString(input);
		}
	}
}
