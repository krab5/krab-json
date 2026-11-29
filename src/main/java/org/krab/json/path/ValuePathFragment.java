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

import org.krab.json.JsonValue;

/// This class represents a path fragment for matching values. It
/// is composed of a [value matcher][ValueMatcher] and an expected type.
/// 
/// Syntactically, it corresponds to `=<value>::<type>` (with the type fragment
/// being optional).
/// 
/// @author krab5
/// @version 1.0
final class ValuePathFragment implements PathFragment {
	/// The value matcher for this fragment
	private final ValueMatcher valueMatcher;
	
	/// The expected type of the values to be matched
	private final FragmentType fragmentType;
	
	
	/// Construct a value path fragment from its matcher and type.
	/// 
	/// @param valueMatcher the matcher to use in this fragment
	/// @param fragmentType the type to expect when matchin a value
	public ValuePathFragment(ValueMatcher valueMatcher, FragmentType fragmentType) {
		this.valueMatcher = valueMatcher;
		this.fragmentType = fragmentType;
	}

	/// {@inheritDoc}
	/// 
	/// Returns the input value if it matches the matcher and the type.
	@Override
	public Collection<? extends JsonValue> matches(JsonValue value) {
		List<JsonValue> result = new ArrayList<>();
		
		if (this.fragmentType.checkType(value) && this.valueMatcher.matches(value))
			result.add(value);
		
		return result;
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return "=" + this.valueMatcher.toString() + "::" + this.fragmentType.toString();
	}
	
	
	/// Create a value path fragment from a string. It is assumed to be
	/// of the form `=<value>::<type>`, `::<type>` or `=<value>`, and a
	/// matcher is "guessed" accordingly.
	/// 
	/// @param input the input to parse
	/// @return the corresponding value path fragment
	/// @throws IllegalArgumentException thrown if the fragment is ill-formed
	public static ValuePathFragment fromString(String input) {
		FragmentType type = FragmentType.ANY_TYPE;
		int typebegin = input.lastIndexOf("::");
		if (typebegin >= 0)
			type = FragmentType.fromString(input.substring(typebegin + 2));
		
		ValueMatcher matcher = new AnyValueMatcher(type);
		if (input.charAt(0) == '=') {
			String valuestr = input.substring(1, typebegin >= 0 ? typebegin : input.length());
			matcher = ValueMatcher.fromString(valuestr, type);
		}
		
		return new ValuePathFragment(matcher, type);
	}
}
