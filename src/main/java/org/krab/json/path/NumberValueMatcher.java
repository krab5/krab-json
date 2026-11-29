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

import java.math.BigDecimal;
import java.math.BigInteger;

import org.krab.json.JsonNumber;
import org.krab.json.JsonValue;

/// Value matcher that matches numbers, either exactly or using a
/// range, which may be open on either side (`[,u]`, `[l,]` or `[l,u]`).
/// 
/// Number matching is a tad complex as [JsonNumber][org.krab.json.JsonNumber]s
/// may hold any number (integrals, decimals, big numbers, ...). The solution that
/// was chosen is to use [BigInteger][java.math.BigInteger]s for integral types,
/// and [BigDecimal][java.math.BigDecimal] for decimal types. This is not the
/// fastest solution, but it works in every case without too much boilerplate 
/// code.
/// 
/// @author krab5
/// @version 1.0
final class NumberValueMatcher implements ValueMatcher {
	/// Represent a _bound_ of an interval. An infinite bound (`infinite = true`)
	/// can be both a negative and positive infinity, depending on which method
	/// is called (`above` or `below`).
	public static class Bound {
		/// Value of the bound, as a number (a `BigInteger` or a `BigDecimal`)
		private Number num;
		
		/// Flag to denote a bound as being infinite
		private boolean infinite = false;
		
		
		/// Create a (finite) bound from a big integer.
		/// 
		/// @param num value of the bound
		public Bound(BigInteger num) { 
			this.num = num;
		}
		
		/// Create a (finite) bound from a big decimal.
		/// 
		/// @param num value of the bound
		public Bound(BigDecimal num) {
			this.num = num;
		}
		
		/// Create an infinite bound.
		public Bound() {
			this.infinite = true;
		}
		
		/// Test whether the given value (a big integer) is above or equal to this
		/// bound. If the bound is infinite, this always return true
		/// (simulating a negative infinity bound).
		/// 
		/// @param value value to test, as a big integer
		/// @return true iff `value` &geq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isAbove(BigInteger value) {
			if (this.infinite)
				return true;
			else if (this.num instanceof BigInteger bound)
				return bound.compareTo(value) <= 0;
			else if (this.num instanceof BigDecimal bound)
				return bound.toBigInteger().compareTo(value) <= 0;
			else
				throw new Error("NumberValueMatcher.Bound#isAbove(BigInteger): this.num is not a big number");
		}
		
		/// Test whether the given value (a big decimal) is above or equal to this
		/// bound. If the bound is infinite, this always return true
		/// (simulating a negative infinity bound).
		/// 
		/// @param value value to test, as a big decimal
		/// @return true iff `value` &geq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isAbove(BigDecimal value) {
			if (this.infinite)
				return true;
			else if (this.num instanceof BigInteger bound)
				return new BigDecimal(bound).compareTo(value) <= 0;
			else if (this.num instanceof BigDecimal bound)
				return bound.compareTo(value) <= 0;
			else
				throw new Error("NumberValueMatcher.Bound#isAbove(BigDecimal): this.num is not a big number");
		}
		
		/// Test whether the value, given as a long integer, is above or equal to the given
		/// bound. If the bound is infinite, this always return true.
		/// 
		/// @param value value to test
		/// @return true iff `value` &geq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isAbove(long value) {
			return this.isAbove(BigInteger.valueOf(value));
		}
		
		/// Test whether the value, given as a double, is above or equal to the given
		/// bound. If the bound is infinite, this always return true.
		/// 
		/// @param value value to test
		/// @return true iff `value` &geq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isAbove(double value) {
			return this.isAbove(BigDecimal.valueOf(value));
		}
		
		/// Test whether the given value (a big integer) is below or equal to this
		/// bound. If the bound is infinite, this always return true
		/// (simulating a positive infinity bound).
		/// 
		/// @param value value to test, as a big integer
		/// @return true iff `value` &leq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isBelow(BigInteger value) {
			if (this.infinite)
				return true;
			else if (this.num instanceof BigInteger bound)
				return bound.compareTo(value) >= 0;
			else if (this.num instanceof BigDecimal bound)
				return bound.toBigInteger().compareTo(value) >= 0;
			else
				throw new Error("NumberValueMatcher.Bound#isAbove(BigInteger): this.num is not a big number");
		}
		
		/// Test whether the given value (a big decimal) is below or equal to this
		/// bound. If the bound is infinite, this always return true
		/// (simulating a positive infinity bound).
		/// 
		/// @param value value to test, as a big decimal
		/// @return true iff `value` &leq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isBelow(BigDecimal value) {
			if (this.infinite)
				return true;
			else if (this.num instanceof BigInteger bound)
				return new BigDecimal(bound).compareTo(value) >= 0;
			else if (this.num instanceof BigDecimal bound)
				return bound.compareTo(value) >= 0;
			else
				throw new Error("NumberValueMatcher.Bound#isAbove(BigDecimal): this.num is not a big number");
		}
		
		/// Test whether the value, given as a long integer, is below or equal to the given
		/// bound. If the bound is infinite, this always return true.
		/// 
		/// @param value value to test
		/// @return true iff `value` &leq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isBelow(long value) {
			return this.isBelow(BigInteger.valueOf(value));
		}
		
		/// Test whether the value, given as a double, is below or equal to the given
		/// bound. If the bound is infinite, this always return true.
		/// 
		/// @param value value to test
		/// @return true iff `value` &leq; `num` or if the bound is infinite
		/// @throws Error when the num attribute is not a big number (impossible in theory)
		public boolean isBelow(double value) {
			return this.isAbove(BigDecimal.valueOf(value));
		}
		
		/// {@inheritDoc}
		@Override
		public String toString() {
			return this.infinite ? "" : this.num.toString();
		}
	}
	
	/// A reasonable epsilon to calculate a range from a single big decimal,
	/// to avoid attempting to compare two decimal values with equality...
	private final static double EPSILON = 1e-6;
	
	/// The lower bound of this matcher
	private final Bound lower,
	/// The upper bound of this matcher
						upper;
	
	/// Create a number value matcher from its bounds.
	/// 
	/// @param lower the matcher's lower bound
	/// @param upper the matcher's upper bound
	public NumberValueMatcher(Bound lower, Bound upper) {
		this.lower = lower;
		this.upper = upper;
	}
	
	/// Test if a value is within the bound of this matcher, i.e.,
	/// that `lower` &leq; `value` &leq; `upper`, with `lower` or `upper`
	/// potentially infinite. This method is
	/// "self-overloading` by using genericity, to account for all
	/// the authorized types a [JsonNumber][org.krab.json.JsonNumber] can
	/// contain.
	/// 
	/// @param <T> [Number] subclass to handle comparisons correctly (i.e.,
	///         detect if the number is integral or fractional)
	/// @param value the value to test
	/// @return true if the value is within the bounds of this matcher
	private <T extends Number> boolean inBounds(T value) {
		if (value instanceof BigInteger bigint)
			return this.lower.isAbove(bigint) && this.upper.isBelow(bigint);
		else if (value instanceof BigDecimal bigdec)
			return this.lower.isAbove(bigdec) && this.upper.isBelow(bigdec);
		else if (value instanceof Byte
			  || value instanceof Short
			  || value instanceof Integer
			  || value instanceof Long)
			return this.lower.isAbove(value.longValue()) && this.upper.isBelow(value.longValue());
		else if (value instanceof Float
			  || value instanceof Double)
			return this.lower.isAbove(value.doubleValue()) && this.upper.isBelow(value.doubleValue());
		else
			return false;
	}

	/// {@inheritDoc}
	/// 
	/// This return true if the value is a [JsonNumber][org.krab.json.JsonNumber] and
	/// if its value is within this matcher's bounds.
	@Override
	public boolean matches(JsonValue value) {
		return value instanceof JsonNumber num && this.inBounds(num.getValue());
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return "[" + this.lower + "-" + this.upper + "]";
	}
	
	/// Create a number value matcher from a string. Such a matcher is
	/// either a number directly or a range consisting of two number separated
	/// by a comma and in between opening and closing square brackets. The
	/// bounds of the range may be left blank or equal to `*` to denote an
	/// infinite bound.
	/// 
	/// For integral numbers, providing a single number `n` will create the
	/// range `[n,n]`. For decimal numbers, a single number `x` will create the
	/// range `[x - ε, x + ε]`, because equality on fractional numbers is rarely
	/// a good idea.
	/// 
	/// @param input the input to be parsed
	/// @return the corresponding number value matcher
	/// @throws IllegalArgumentException thrown if the input is ill-formed
	public static NumberValueMatcher fromString(String input) {
		if (input.startsWith("[")) {
			if (!input.endsWith("]"))
				throw new IllegalArgumentException("number ranges are surrounded by square brackets [..,..]");
			
			int carretid = input.indexOf(',');
			
			if (carretid < 0)
				throw new IllegalArgumentException("number ranges must contain a comma [..,..]");
			
			String left = input.substring(1, carretid);
			String right = input.substring(carretid + 1, input.length() - 1);
			Bound lower, upper;
			
			try {
				if (left.equals("*") || left.isBlank())
					lower = new Bound();
				else if (left.indexOf('.') >= 0 || left.indexOf('e') >= 0 || left.indexOf('E') >= 0)
					lower = new Bound(new BigDecimal(left));
				else
					lower = new Bound(new BigInteger(left));
				
				if (right.equals("*") || right.isBlank())
					upper = new Bound();
				else if (right.indexOf('.') >= 0 || left.indexOf('e') >= 0 || left.indexOf('E') >= 0)
					upper = new Bound(new BigDecimal(right));
				else
					upper = new Bound(new BigInteger(right));
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("in '" + input + "', expected correctly formed numbers, blank or '*'", e);
			}
			
			return new NumberValueMatcher(lower, upper);
		} else {
			try {
				if (input.indexOf('.') >= 0)
					return new NumberValueMatcher(
							new Bound(new BigDecimal(input).subtract(BigDecimal.valueOf(EPSILON))),
							new Bound(new BigDecimal(input).add(BigDecimal.valueOf(EPSILON)))
						);
				else
					return new NumberValueMatcher(
							new Bound(new BigInteger(input)),
							new Bound(new BigInteger(input))
						);
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("ill-formed number '" + input + "'", e);
			}
		}
	}

}
