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

import org.krab.json.JsonString;
import org.krab.json.util.JsonVisitor;

/// This library's implementation of the [JsonString][org.krab.json.JsonString]
/// interface. Nothing particularly interesting about this implementation, it is
/// quite standard and uses a [String] field to store its value.
/// 
/// @author krab5
/// @version 1.0
class JsonStringImpl extends JsonValueImpl implements JsonString {
	/// The internal value, a Java string
	private String value;
	
	
	/// Construct an instance from its value.
	/// 
	/// @param value this instance's value
	public JsonStringImpl(String value) {
		this.value = value;
	}
	
	/// {@inheritDoc}
	@Override
	public String getValue() {
		return this.value;
	}
	
	/// {@inheritDoc}
	@Override
	public void setValue(String value) {
		this.value = value;
	}
	
	/// {@inheritDoc}
	@Override
	public <P> void accept(JsonVisitor<P> visitor, P param) throws Throwable {
		visitor.visitValue(param, this.value);
	}
	
	/// {@inheritDoc}
	/// 
	/// Two objects are equal if they are both `JsonString`s and if their
	/// value is equal when using the `equals`.
	@Override
	public boolean equals(Object other) {
		return this == other || (other != null && other instanceof JsonString str &&
				this.getValue().equals(str.getValue()));
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return "\"" + this.value + "\"";
	}
}
