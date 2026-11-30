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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.krab.json.JsonObject;
import org.krab.json.JsonValue;

/// This class represents a path fragment for matching a key in an
/// object.
/// 
/// Such a fragment is of the form `/<matcher>` where `<matcher>` is
/// either:
///  - the one matching everything `*` ([AnyStringValueMatcher])
///  - the one matching with a regex `!...!` ([RegexStringValueMatcher])
///  - the one matching with a glob, in between single or double quotes,
///    or not delimited ([GlobStringValueMatcher])
/// 
/// When processed on an object, the fragment returns every value associated
/// with a key matched by the matcher.
/// 
/// @author krab5
/// @version 1.0
final class ObjectPathFragment implements PathFragment {
	/// The matcher deciding which key is to be explored
	private final StringValueMatcher keyMatcher;
	
	
	/// Create an object path fragment from its string value matcher.
	/// 
	/// @param keyMatcher a string value matcher corresponding to the set of keys
	///        matched by this fragment
	public ObjectPathFragment(StringValueMatcher keyMatcher) {
		this.keyMatcher = keyMatcher;
	}
	
	/// {@inheritDoc}
	///
	/// Matches the given value, returning every object mapped to a
	/// key matched by the matcher.
	@Override
	public Collection<? extends JsonValue> matches(JsonValue value) {
		List<JsonValue> result = new ArrayList<>();
		if (value instanceof JsonObject obj) {
			for (String k : obj.keyList()) {
				if (this.keyMatcher.matches(k))
					result.add(obj.get(k));
			}
		}
		
		return result;
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return this.keyMatcher.toString();
	}
	
	/// Create an object path fragment from a given input string.
	/// 
	/// @param input the string to be parsed
	/// @return the newly created object path fragment
	/// @throws IllegalArgumentException thrown if the input is ill-formed
	public static ObjectPathFragment fromString(String input) {
		return new ObjectPathFragment(StringValueMatcher.fromString(input, false));
	}
}
