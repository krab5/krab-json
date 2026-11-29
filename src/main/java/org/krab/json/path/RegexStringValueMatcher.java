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

import java.util.regex.Pattern;

/// String value matcher associated with a regular expression or regex.
/// The underlying regex "engine" is Java's default one ([java.util.regex]).
/// 
/// Regexes matchers are always surrounded by bangs (`!`). Mid-regex bangs
/// must be escaped lest they will cause early termination and very probably
/// an exception.
/// 
/// @author krab5
/// @version 1.0
final class RegexStringValueMatcher extends StringValueMatcher {
	/// Beginning of regex matcher character
	public static final char BEGIN_REGEX = '!';
	
	/// End of regex matcher character
	public static final char END_REGEX = '!';
	
	
	/// This matcher's pattern
	private final Pattern pattern;
	
	
	/// Create a regex string value matcher from the given pattern.
	/// 
	/// @param pattern the pattern to be used by this matcher
	public RegexStringValueMatcher(Pattern pattern) {
		this.pattern = pattern;
	}
	
	/// Create a regex string value matcher from a pattern given as
	/// a string. The standard Java regex definition of regexes apply.
	/// 
	/// @param pattern the pattern to be used by this matcher, as a string
	public RegexStringValueMatcher(String pattern) {
		this.pattern = Pattern.compile(pattern);
	}

	/// {@inheritDoc}
	/// 
	/// The matcher simply checks the input against the matcher's pattern.
	@Override
	public boolean matches(String input) {
		return this.pattern.matcher(input).matches();
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return "" + BEGIN_REGEX + this.pattern.pattern() + END_REGEX;
	}

}
