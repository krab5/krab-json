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

/// Utility class used by various class in this package.
/// 
/// @author krab5
/// @version 1.0
abstract class Utils {
	/// Constructor (do not use).
	private Utils() {}
	
	
	/// Find the next given character that is: 1) not escaped (`\\/`) and 2) not within
	/// a regex fragment (`!...!`), starting at the given index.
	/// 
	/// @param input the string to scour
	/// @param begin the starting index to consider (the string will be browsed starting
	///          at this index)
	/// @param target the character to "find"
	/// @return the index of `target` in `input`, with `target` &geq; `begin`. If there is
	///          no such target, a value outside of the input's bounds is returned
	public static int nextUnescapedOutRegex(String input, int begin, char target) {
		int i;
		boolean skipNext = false, isRegex = false;
		for (i = begin; i < input.length() && (skipNext || isRegex || input.charAt(i) != target); i++) {
			if (input.charAt(i) == '\\') {
				skipNext = !skipNext;
				continue;
			}
			
			if (!skipNext && input.charAt(i) == '!') {
				isRegex = !isRegex;
			}
			
			skipNext = false;
		}
		
		return i;
	}
	
	/// Un-escpae the given list of chars in the input; that is, transform any
	/// `\\<char>` into `<char>`, where `<char>` is a character given as argument.
	/// 
	/// @param input the string to un-escape
	/// @param chars the characters to look for
	/// @return un-escaped string
	public static String unescape(String input, char... chars) {
		String output = "";
		boolean slash = false;
		int i = 0;
		
		while (i < input.length()) {
			if (!slash && input.charAt(i) == '\\') {
				slash = true;
			} else if (slash) {
				boolean unescaped = false;
				for (char c : chars) {
					if (input.charAt(i) == c) {
						output += c;
						unescaped = true;
					}
				}
				
				if (!unescaped)
					output += "\\" + input.charAt(i);

				slash = false;
			} else {
				output += input.charAt(i);
				slash = false;
			}
			
			i++;
		}
		
		return output;
	}
	
	/// Un-escape an input specifically for single quotes, double quotes
	/// and backslashes. This is useful to turn string representations into
	/// string _values_ (e.g., `"abc\\"def"` into `abc"def").
	/// 
	/// @param input the input where un-escaping shall be performed
	/// @return input where single/double quotes and backslashes are un-escaped
	public static String unescape(String input) {
		return unescape(input, '"', '\'', '\\');
	}
}
