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
package org.krab.json.impl;

import org.krab.json.JsonNumber;
import org.krab.json.util.JsonVisitor;

/// This library's implementation of the [JsonNumber][org.krab.json.JsonNumber]
/// interface. The implementation uses "small" types (`int`, `double`) when
/// possible, and big numbers when necessary.
/// 
/// @author krab5
/// @version 1.0
class JsonNumberImpl extends JsonValueImpl implements JsonNumber {
	/// Decimal's value
	private Number value;
	
	
	/// Create an instance from a given double value.
	/// 
	/// @param value the double value
	public JsonNumberImpl(Number value) {
		this.value = value;
	}
	
	/// {@inheritDoc}
	@Override
	public Number getValue() {
		return this.value;
	}

	/// {@inheritDoc}
	@Override
	public void setValue(Number value) {
		this.value = value;
	}
	
	/// {@inheritDoc}
	@Override
	public <P> void accept(JsonVisitor<P> visitor, P param) throws Throwable {
		visitor.visitValue(param, this.value);
	}
	
	/// {@inheritDoc}
	@Override
	public boolean equals(Object other) {
		return this == other || (other != null && other instanceof JsonNumber num &&
				JsonNumber.numberEquals(this.value, num.getValue()));
	}

	/// {@inheritDoc}
	/// 
	/// The value is turned into string using the canonical [Number#toString].
	@Override
	public String toString() {
		return this.value.toString();
	}
	
	
}
