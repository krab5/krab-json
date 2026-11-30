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

import org.krab.json.JsonString;
import org.krab.json.JsonValue;

/// Specifies a particular category of value matchers specialized in strings.
/// 
/// The class factors matching JSON string by proposing to implement a matcher
/// for a string rather than for any JSON value. It is also equipped with the [#fromString]
/// creation method determining which matcher corresponds to an input string.
/// 
/// @author krab5
/// @version 1.0
sealed abstract class StringValueMatcher implements ValueMatcher
		permits AnyStringValueMatcher, GlobStringValueMatcher, RegexStringValueMatcher {
	
	/// Default constructor.
	public StringValueMatcher() {}
	
	/// Matches the given string.
	/// 
	/// @param input input to check
	/// @return true iff the input is successfully matched by the matcher
	public abstract boolean matches(String input);
	
	/// {@inheritDoc}
	/// 
	/// This matcher checks that a value is a string and sends its content to 
	/// [#matches(String)].
	@Override
	public boolean matches(JsonValue value) {
		return (value instanceof JsonString str) && this.matches(str.getValue());
	}
	
	
	/// Create a string value matcher from the given input, determining which
	/// matcher is best specified by it. A boolean enables controlling whether
	/// globs have to be quoted (for values) or not (for keys).
	/// 
	/// A string matcher consists either of:
	///   - a regex in between bangs: `!...!`
	///   - a glob, in optional (or not) single or double quotes: `'...'`, `"..."`, `...`
	///   - the special "any" value matcher that always matches a string: `*`
	/// 
	/// Anything else is considered ill-formed.
	/// 
	/// @param input the string to turn into a matcher
	/// @param quoted set to true to force globs to be quoted (otherwise, unquoted
	///         globs are allowed)
	/// @return the newly created string matcher
	/// @throws IllegalArgumentException if the input is ill-formed
	public static StringValueMatcher fromString(String input, boolean quoted) {
		if (input.charAt(0) == RegexStringValueMatcher.BEGIN_REGEX) {
			if (input.charAt(input.length() - 1) != RegexStringValueMatcher.END_REGEX)
				throw new IllegalArgumentException("regex matching fragments must be surrounded by '" 
					+ RegexStringValueMatcher.BEGIN_REGEX + "','" + RegexStringValueMatcher.END_REGEX + "'");
			return new RegexStringValueMatcher(input.substring(1, input.length() - 1));
		} else if (quoted && (input.charAt(0) == '"' || input.charAt(0) == '\'')) {
			if (input.charAt(input.length() - 1) != input.charAt(0))
				throw new IllegalArgumentException("expected string to be surrounded by single or double quotes");
			return GlobStringValueMatcher.fromString(
					Utils.unescape(input.substring(1, input.length() - 1)));
		} else if (input.equals("*")) {
			return new AnyStringValueMatcher();
		} else if (!quoted) {
			return GlobStringValueMatcher.fromString(input);
		} else {
			throw new IllegalArgumentException("expected string or regex");
		}
	}
}
