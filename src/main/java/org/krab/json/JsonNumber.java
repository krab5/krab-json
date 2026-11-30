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
package org.krab.json;

import java.math.BigDecimal;
import java.math.BigInteger;

/// Interface specifying a JSON number, which is any signed integer or
/// decimal. Implementations of this interface must ensure that any number
/// can be stored: the [specification](https://www.json.org/json-en.html)
/// does not give any specifics about the type of integers/decimals a
/// JSON value can hold, so an implementation shall be capable of storing
/// at least what is needed for the specific use-case of that implementation.
/// 
/// The provided default implementation uses normal numbers when possible,
/// and big numbers when needed, meaning it can store "any" number effectively.
/// 
/// @author krab5
/// @version 1.0
public interface JsonNumber extends JsonValue {
	/// Returns the value contained in that object.
	/// 
	/// @return that object's value
	Number getValue();
	
	/// Sets the value of the number contained in that object.
	/// 
	/// @param value the number to set this object with
	void setValue(Number value);
	
	
	/// Determines if two numbers are equal. This method might be a bit
	/// contentious, because it does more than verifying the equality of
	/// values given identical classes. Indeed, it tries to "coerce" (term
	/// used very loosely) values to be able to compare them. More precisely,
	/// it tries to use the right big number and cast a and b into that big
	/// number to perform the comparison.
	/// 
	/// This equality function should abide by the equality rules (reflexivity,
	/// symmetry, transitivity). It will return false when the numbers are
	/// of a different "nature", i.e. decimal vs integral.
	/// 
	/// @param a first number
	/// @param b second number
	/// @return true iff a is semantically equal to b
	public static boolean numberEquals(Number a, Number b) {
		if (a == b || a.equals(b))
			return true;
		else if (a instanceof BigInteger bigint)
			return bigintEquals(bigint, b);
		else if (a instanceof Long
			  || a instanceof Integer
			  || a instanceof Short
			  || a instanceof Byte)
			return bigintEquals(BigInteger.valueOf(a.longValue()), b);
		else if (a instanceof BigDecimal bigdec)
			return bigdecEquals(bigdec, b);
		else if (a instanceof Float
			  || a instanceof Double)
			return bigdecEquals(BigDecimal.valueOf(a.doubleValue()), b);
		else
			return false;
	}
	
	/// Test equality between numbers, with the the first number a big
	/// integer.
	/// 
	/// @param a first number, a big integer
	/// @param b second number
	/// @return true iff a and b are semantically equal
	private static boolean bigintEquals(BigInteger a, Number b) {
		if (b instanceof BigInteger bigint)
			return a.equals(bigint);
		else if (b instanceof Long
			  || b instanceof Integer
			  || b instanceof Short
			  || b instanceof Byte)
			return a.equals(BigInteger.valueOf(b.longValue()));
		else
			return false;
	}
	
	/// Test equality between numbers, with the the first number a big
	/// decimal.
	/// 
	/// @param a first number, a big decimal
	/// @param b second number
	/// @return true iff a and b are semantically equal
	private static boolean bigdecEquals(BigDecimal a, Number b) {
		if (b instanceof BigDecimal bigdec)
			return a.equals(bigdec);
		else if (b instanceof Float 
			  || b instanceof Double)
			return a.equals(BigDecimal.valueOf(b.doubleValue()));
		else
			return false;
	}
}
