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
import java.util.Optional;

import org.krab.json.JsonArray;
import org.krab.json.JsonValue;

/// This class represents an path fragment matching a set of array indices.
/// 
/// This fragment's syntax is of the form `/[<indices>]`, where `<indices>`
/// is a list of ranges and alone values.
/// 
/// @author krab5
/// @version 1.0
final class ArrayPathFragment implements PathFragment {
	/// Set of array indices, or [empty][java.util.Optional#empty] if the
	/// fragment shall match every indices
	private final Optional<ArrayIndices> arrayIndices;
	
	/// Construct an instance from an optional set of array indices.
	/// 
	/// @param arrayIndices the array indices to use or `empty` if the fragment
	///        must match any index
	public ArrayPathFragment (Optional<ArrayIndices> arrayIndices) {
		this.arrayIndices = arrayIndices;
	}

	/// {@inheritDoc}
	/// 
	/// If the value is a [JsonArray][org.krab.json.JsonArray], returns the values
	/// of that array which index is matched by the set of array indices.
	@Override
	public Collection<? extends JsonValue> matches(JsonValue value) {
		List<JsonValue> result = new ArrayList<>();
		
		if (value instanceof JsonArray arr) {
			Iterable<Integer> indices = this.arrayIndices.isPresent()
					? this.arrayIndices.get()
					: new ArrayIndices.Range(0, arr.getSize());
					
			for (int i : indices) {
				if (i < arr.getSize())
					result.add(arr.get(i));
			}
		}
		
		return result;
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		if (this.arrayIndices.isPresent())
			return "[" + this.arrayIndices.get().toString() + "]";
		else
			return "[*]";
	}
	
	/// Create an array path fragment from a string, which is presumably a
	/// list of ranges delimited by square brackets, or the special `[*]` matching
	/// every indices.
	/// 
	/// @param input the input string to parse
	/// @return the newly created instance represented by that string
	/// @throws IllegalArgumentException thrown if the input is not exactly surrounded by square
	///            brackets, or if the ranges are ill-formed
	public static ArrayPathFragment fromString(String input) {
		if (input.charAt(0) != '[' || input.charAt(input.length() - 1) != ']') {
			throw new IllegalArgumentException("array-type fragments must be of the formt [...]");
		}
		
		if (input.equals("[*]"))
			return new ArrayPathFragment(Optional.empty());
		else
			return new ArrayPathFragment(
					Optional.of(ArrayIndices.fromString(input.substring(1, input.length() - 1))));
	}
	
}
