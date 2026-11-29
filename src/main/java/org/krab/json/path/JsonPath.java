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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.krab.json.JsonValue;

/// This class defines a JSON path, for querying JSON values.
/// 
/// For a detailed explanation on how JSON paths work see the description
/// of the [package][org.krab.json.path].
/// 
/// @author krab5
/// @version 1.0
public class JsonPath {
	/// Internal type representing the actual path, together with primitives
	/// for "exploring" its fragments.
	private static class Path {
		/// List of fragments making up the path
		private List<PathFragment> fragments = new ArrayList<>();
		
		/// Create a path from a list of fragments. The list is added
		/// (copied) to the internal representation; this is crucial as
		/// said internal representation will evolve
		/// 
		/// @param fragments the path's fragments
		public Path(List<PathFragment> fragments) {
			this.fragments.addAll(fragments);
		}
		
		/// Advance the path; i.e., remove the head (or "consume" it).
		public void advance() {
			if (!this.fragments.isEmpty())
				this.fragments.removeFirst();
		}
		
		/// Retrieve the path's head, which is the first element in the
		/// remaining list of fragment. The method returns [Optional.empty][java.util.Optional]
		/// if the path has no head (= it is empty).
		/// 
		/// @return the head, if it exists
		public Optional<PathFragment> head() {
			if (!this.fragments.isEmpty())
				return Optional.of(this.fragments.getFirst());
			else
				return Optional.empty();
		}
		
		/// Test if the path is empty.
		/// 
		/// @return true iff the past as no more fragments
		public boolean isEmpty() {
			return this.fragments.isEmpty();
		}
		
		/// Copy the path, creating a new path with the same fragments.
		/// Fragments are shared but not the internal list representation.
		/// (this is fine because fragments are immutable).
		/// 
		/// @return the newly created path, containing the same fragments
		///         as this path (at this instant)
		public Path copy() {
			List<PathFragment> fragments = new ArrayList<>();
			fragments.addAll(this.fragments);
			return new Path(fragments);
		}
		
		/// {@inheritDoc}
		@Override
		public String toString() {
			return this.fragments.toString();
		}
	}
	
	/// Internal path representation
	private final Path path;
	
	/// Construct a JSON path from a list of fragments. This constructor
	/// is left with the "package" reach to be used in tests. Otherwise
	/// it should not be used, and the `makePath` methods should be used
	/// instead.
	/// 
	/// @param fragments list of fragments composing the path
	JsonPath(List<PathFragment> fragments) {
		this.path = new Path(fragments);
	}
	
	/// The main function of the class. This takes as input a collection of values
	/// and returns a new set of values corresponding to "applying" the path
	/// on each value. This effectively conducts the querying on the values.
	/// 
	/// @param values values to be filtered
	/// @return a collection of the values obtained when apply the path to the
	///         values
	public Set<? extends JsonValue> filter(Collection<? extends JsonValue> values) {
		Set<JsonValue> result = new HashSet<>(values);
		Path front = this.path.copy();
		
		while (!result.isEmpty() && !front.isEmpty()) {
			PathFragment head = front.head().get();
			front.advance();
			
			Set<JsonValue> tmp = new HashSet<>();
			
			for (JsonValue value : result)
				tmp.addAll(head.matches(value));
			
			result.clear();
			result.addAll(tmp);
		}
		
		return result;
	}
	
	/// Applies a path on a single value. This is a convenient wrapper
	/// for [#filter<Collection)], and it works essentially the same way.
	/// 
	/// @param value value to be "filtered" or queried
	/// @return a collection of values matching the path for the given value
	public Set<? extends JsonValue> filter(JsonValue value) {
		return this.filter(List.of(value));
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return this.path.toString();
	}
	
	
	/// Convenient wrapper that applies a path to filter a value.
	/// This essentially does `path.filter(value)`, but in a static
	/// method.
	/// 
	/// @param value value to be filtered
	/// @param path path to use for filtering
	/// @return a collection of values matching the path for the given value
	public static Set<? extends JsonValue> filter(JsonValue value, JsonPath path) {
		return path.filter(value);
	}
	
	/// Convenient wrapper that applies a path, given as a string, to filter
	/// a value. This is essentially an equivalent of `JsonPath.makePath(path).filter(value)`.
	/// 
	/// @param value value to filtered
	/// @param path path to use for filtering, as a string
	/// @return a collection of values matching the path for the given value
	/// @throws IllegalArgumentException thrown if the path is ill-formed
	public static Set<? extends JsonValue> filter(JsonValue value, String path) {
		return JsonPath.makePath(path).filter(value);
	}
	
	/// Create a path from a list of fragments, each of which are given using
	/// a string. The method parses each string of the list into a fragment.
	/// 
	/// @param fragments fragments composing the path, as strings
	/// @return the created path
	/// @throws IllegalArgumentException thrown if a fragment is ill-formed
	public static JsonPath makePath(List<String> fragments) {
		List<PathFragment> fragmentList = new ArrayList<>();
		
		for (String frag : fragments)
			fragmentList.add(PathFragment.fromString(frag));
		
		return new JsonPath(fragmentList);
	}
	
	/// Create a path from an array of fragments, given in a variadic way.
	/// The method parses each string of the array into a fragment.
	/// 
	/// @param fragments array of fragments making up the path
	/// @return the created path
	/// @throws IllegalArgumentException thrown if a fragment is ill-formed
	public static JsonPath makePath(String... fragments) {
		return makePath(List.of(fragments));
	}
	
	/// Create a path from a string, following the syntax described in the
	/// [package's documentation][org.krab.json.path].
	/// 
	/// The function essentially splits the input around (unescaped) `/`,
	/// then parses each fragment separately.
	/// 
	/// @param path the input path specification as a string
	/// @return the resulting path
	/// @throws IllegalArgumentException if the path is ill-formed
	public static JsonPath makePath(String path) {
		List<String> fragments = new ArrayList<>();
		int i = 0;
		
		while (i < path.length()) {
			int tmp = Utils.nextUnescapedOutRegex(path, i, '/');
			
			if (tmp == i) {
				i++;
			} else {
				fragments.add(Utils.unescape(path.substring(i, tmp), '/'));
				i = tmp;
			}
		}
		
		return makePath(fragments);
	}
	
	
}
