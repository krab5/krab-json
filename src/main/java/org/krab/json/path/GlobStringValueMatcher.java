/* krab-json - <description>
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
import java.util.Arrays;
import java.util.List;

/// String value matcher that matches a string against a _glob_.
/// 
/// A glob is a sequence of symbols interspersed with "holes"
/// that match any sequence of symbols. Said holes are represented by stars `*`,
/// which may be escaped with `\\` to match the actual `*` character.
/// 
/// A glob matches a string if the string corresponds to the segments in
/// between holes. For instance, `"abc*def"` matches `"abcdef"`, `"abc def"`,
/// `"abcxxxxxxxxxxdef`", etc. but not `xxabc def` (no glob at the beginning),
/// nor `"abc ef` (missing `d`), etc.
/// 
/// Note that a hole may appear at the beginning or end of the glob; matching
/// is done as if there was a "ghost" beginning and ending symbol in every string.
/// 
/// @author krab5
/// @version 1.0
final class GlobStringValueMatcher extends StringValueMatcher {
	/// List of "fragments", i.e., the sequences of symbols between holes
	private final List<String> fragments = new ArrayList<>();
	
	
	/// Create a glob string value matcher based on a list of fragments (stuff
	/// between the holes). Empty fragments at the start and/or the end enables
	/// allowing characters before the first segment and after the last one,
	/// respectively.
	/// 
	/// @param fragments list of sequence of symbols in between the holes
	public GlobStringValueMatcher(List<String> fragments) {
		this.fragments.addAll(fragments);
	}
	
	/// Alternative variadic constructor where fragments are given as a sequence
	/// of strings.
	/// 
	/// @param fragments the glob matcher's fragments (stuff between holes)
	public GlobStringValueMatcher(String... fragments) {
		this(Arrays.asList(fragments));
	}

	/// {@inheritDoc}
	/// 
	/// Matches the given input. The algorithm consists in finding the
	/// next occurrence of the fragment after an id, then update the id using
	/// the found id and fragment length, and goes to the next fragment.
	/// The algorithm stops when the id goes beyond the input's length, or if
	/// the result is false anyway, or if there are no more fragment to test, 
	/// whichever comes first. Then, we check that every remaining fragments
	/// are empty and that either the id is past the input's length, or the
	/// last fragment is empty (indicated a terminating glob).
	@Override
	public boolean matches(String input) {
		System.out.println("matching \"" + input + "\" with " + this.toString());
		boolean result = true;
		int id = 0, fragment = 0, nextid;

		while (result && id < input.length() && fragment < this.fragments.size()) {
			System.out.println("string=\"%s\", fragment=%s".formatted(
					input.substring(id), this.fragments.get(fragment)));
			nextid = input.indexOf(this.fragments.get(fragment), id);
			
			if (nextid < 0) {
				result = false;
			} else {
				id = nextid + this.fragments.get(fragment).length();
				fragment++;
			}
		}
		
		result = result
			  && this.fragments.subList(fragment, this.fragments.size()).stream().allMatch(String::isEmpty)
			  && (id >= input.length() || this.fragments.getLast().isEmpty());
		
		return result;
	}

	/// {@inheritDoc}
	@Override
	public String toString() {
		return String.join("*", this.fragments);
	}
	
	/// Creates a glob string value matcher from a string. The string
	/// is considered to not be delimited by anything, and it identifies
	/// and "un-escape" the `\\*` combination (and `\\\\` of course).
	/// 
	/// @param input the input to be parsed
	/// @return the glob string value matcher
	public static GlobStringValueMatcher fromString(String input) {
		List<String> fragments = new ArrayList<>();
		
		boolean skipNext = false;
		int i = 0, checkpoint = 0;
		
		for (i = 0; i < input.length(); i++) {
			if (!skipNext && input.charAt(i) == '*') {
				fragments.add(input.substring(checkpoint, i));
				checkpoint = i + 1;
				skipNext = false;
			} else if (!skipNext && input.charAt(i) == '\\') {
				skipNext = true;
			} else if (skipNext) {
				skipNext = false;
			}
		}
		
		if (checkpoint <= input.length())
			fragments.add(input.substring(checkpoint));
		
		return new GlobStringValueMatcher(
				fragments.stream().map(x -> x.replace("\\*", "*")).toList() // un-escape
			);
	}
	
}
