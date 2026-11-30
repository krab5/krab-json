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
import java.util.Iterator;
import java.util.List;

/// Represents a set of indices expressed as a list of ranges, used for
/// [ArrayPathFragment]s.
/// 
/// @author krab5
/// @version 1.0
class ArrayIndices implements Iterable<Integer> {
	/// Represents one range, with a lower and upper bound.
	/// 
	/// Ranges have to be inhabited (`lower` &leq; `upper`) and positive. They are comparable to
	/// allow merging range that overlap (i.e., `[1-3,2-6,6]`). The range is
	/// also iterable, and the iterator just enumerates the values between
	/// lower and upper (included).
	public static class Range implements Iterable<Integer>, Comparable<Range> {
		/// This range's lower bound
		public final int lower,
		/// This range's upper bound
						 upper;
		
		/// Construct a range from its lower and upper bounds.
		/// 
		/// The range must be inhabited and positive, meaning `lower`
		/// &geq; 0 and `lower` &leq; `upper`.
		/// 
		/// @param lower the lower bound
		/// @param upper the upper bound
		/// @throws IllegalArgumentException thrown if the range is inhabited or
		///        the lower bound is negative
		public Range(int lower, int upper) {
			this.lower = lower;
			this.upper = upper;
			
			if (this.upper < this.lower)
				throw new IllegalArgumentException(String.format(
						"this range [%d-%d] would be empty"
						, lower, upper));
			if (this.lower < 0)
				throw new IllegalArgumentException("lower bound of range cannot be negative");
		}
		
		/// Construct a range from a single value, resulting in the range
		/// `[<value>-<value>]`. The range is always inhabited but the value
		/// still has to be positive or null.
		/// 
		/// @param value lower and upper bound
		/// @throws IllegalArgumentException thrown if the value is negative
		public Range(int value) {
			this(value, value);
		}
		
		/// {@inheritDoc}
		/// 
		/// Ranges are ordered by lower bound (this is the most efficient
		/// for the use of ranges).
		@Override
		public int compareTo(Range other) {
			return Integer.compare(this.lower, other.lower);
		}
		
		/// Test if the given value is in the range.
		/// 
		/// @param value value to test
		/// @return true iff `lower` &leq; `value` &leq; `upper`
		public boolean isIn(int value) {
			return this.lower <= value && value <= this.upper;
		}
		
		/// Test if this range intersects another range. This method is
		/// commutative and reflexive.
		/// 
		/// @param other the range to test
		/// @return true iff other and this overlap
		public boolean intersects(Range other) {
			return this.isIn(other.lower) || this.isIn(other.upper);
		}
		
		
		/// Calculate the union of two overlapping ranges, which is itself
		/// a (inhabited) range. This method is commutative and idempotent.
		/// 
		/// @param other range to union with
		/// @return range resulting in merging this and other
		/// @throws IllegalArgumentException thrown if the ranges are disjoint
		public Range union(Range other) {
			if (!this.intersects(other))
				throw new IllegalArgumentException("can only union intersecting ranges (no disjoint ranges allowed)");
			return new Range(
					Math.min(this.lower, other.lower),
					Math.max(this.upper, other.upper));
		}
		
		/// Calculate the intersection of two ranges, which is itself
		/// a inhabited ranges IF the ranges intersect. This method is
		/// commutative and idempotent.
		/// 
		/// @param other the range to intersect with
		/// @return the range resulting of the intersection of this and other
		/// @throws IllegalArgumentException thrown if the resulting range is inhabited,
		///         being caused by both ranges being non-intersecting
		public Range intersection(Range other) {
			return new Range(
					Math.max(this.lower, other.lower),
					Math.min(this.upper, other.upper));
		}
		
		/// {@inheritDoc}
		/// 
		/// Enumerate the integers inside the range, one by one.
		@Override
		public Iterator<Integer> iterator() {
			return new Iterator<Integer> () {
				private int value = Range.this.lower;
				
				@Override
				public boolean hasNext() {
					return value <= Range.this.upper;
				}
				
				@Override
				public Integer next() {
					int tmp = this.value;
					this.value++;
					return tmp;
				}
			};
		}
		
		/// {@inheritDoc}
		@Override
		public String toString() {
			if (this.lower == this.upper)
				return Integer.toString(this.lower);
			else
				return "%d-%d".formatted(this.lower, this.upper);
		}
		
		/// Create a range from a string, which must be of the form `l-u` or `x`,
		/// with `l`, `u` and `x` positive integers (no other caret in the string),
		/// and `l` < `u`. Under these conditions, the resulting range is inhabited.
		/// 
		/// @param input the input string
		/// @return the range presumably represented by the input string
		/// @throws IllegalArgumentException thrown if the values do not respect positiveness and
		///           inhabitation or if the numbers are ill-formed
		public static Range fromString(String input) {
			try {
				int dashid = input.indexOf('-');
				if (dashid < 0) { // Single number
					return new Range(Integer.parseInt(input));
				} else { // Complete range
					return new Range(
							Integer.parseInt(input.substring(0, dashid)),
							Integer.parseInt(input.substring(dashid + 1))
						);
				}
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("an integer was expected, but '" + input + "' was read instead", e);
			}
		}
	}
	
	/// List of ranges composing the indices selector
	private List<Range> parts = new ArrayList<>();
	
	/// Create an instance from a list of ranges. The list is copied
	/// into the internal representation, and then [normalized][#normalize()].
	/// 
	/// @param parts parts to incorporate in this array indices set
	public ArrayIndices(List<Range> parts) {
		this.parts.addAll(parts);
		this.normalize();
	}
	
	/// Create an instance from a list of ranges given as a sequence
	/// of parameters. The resulting list of ranges is [normalized][#normalize()].
	/// 
	/// @param ranges the ranges to be added to the array indices set
	public ArrayIndices(Range... ranges) {
		this(List.of(ranges));
	}

	/// {@inheritDoc}
	/// 
	/// The iterator enumerates each index of the list of ranges, in order.
	/// 
	/// The class makes sure the list of indices is _normalized_, that is,
	/// that it does not contain overlapping ranges and indices that could
	/// be out of order. This way, numbers are yielded in order from smallest
	/// to largest.
	@Override
	public Iterator<Integer> iterator() {
		return new Iterator<Integer>() {
			private Iterator<Integer> current = null;
			private Iterator<Range> partIterator = parts.iterator();

			@Override
			public boolean hasNext() {
				return (current == null && partIterator.hasNext())
					|| (current != null && current.hasNext());
			}

			@Override
			public Integer next() {
				if (current == null) {
					current = partIterator.next().iterator();
				}
				Integer ret = current.next();
				if (!current.hasNext())
					current = null;
				return ret;
			}
			
		};
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return String.join(", ", this.parts.stream().map(Range::toString).toList());
	}
	
	
	/// "Normalize" the list of indices making up this object. Ranges are
	/// sorted based on their lower bound, and overlapping ranges are merged
	/// (union'd). The goal here is that when we iterate on the range, we have
	///   - no duplicate of an index
	///   - indices getting yielded in increasing order
	private void normalize() {
		this.parts.sort(Range::compareTo);
		int i = 0;
		
		while (i < this.parts.size()) {
			if (i + 1 < this.parts.size()) {
				if (this.parts.get(i).intersects(this.parts.get(i + 1))) { // Collapse
					Range surplus = this.parts.get(i + 1);
					this.parts.remove(i + 1);
					this.parts.set(i, this.parts.get(i).union(surplus));
					continue;
				}
			}
			
			i++;
		}
	}
	
	
	/// Creates a set of array indices from a string, consisting in a
	/// comma-separated list of ranges. Ranges must be positive and inhabited.
	/// 
	/// @param input string to be parsed into an array indices set
	/// @return the array indices set parsed from the input
	/// @throws IllegalArgumentException thrown if one of the ranges is not inhabited or negative,
	///            or if the numbers are ill formed
	public static ArrayIndices fromString(String input) {
		List<Range> parts = new ArrayList<>();
		
		for (String part : input.split(","))
			parts.add(Range.fromString(part));
		
		return new ArrayIndices(parts);
	}

}
