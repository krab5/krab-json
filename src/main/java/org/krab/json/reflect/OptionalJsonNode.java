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
package org.krab.json.reflect;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.krab.json.JsonValue;

/// This class represents an optional object together with its JSON value.
/// Presumably, if the optional is inhabited, the JSON value is not [JsonNull][org.krab.json.JsonNull]
/// (and vice versa, hopefully).
/// 
/// This node enables a convenient way to chain `get`s when an object's field is optional.
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class OptionalJsonNode extends JsonNode {
	
	/// Construct an instance from its support (an optional) and its associated
	/// JSON value.
	/// 
	/// @param support the object to tie to this node
	/// @param value the value to tie to this node
	private OptionalJsonNode(Optional<?> support, JsonValue value) {
		super(NodeType.OPTIONAL, support, value);
	}
	
	/// {@inheritDoc}
	/// 
	/// For this class, this is equivalent to calling [java.util.Optional#isPresent()]
	/// on the support object.
	@Override
	public boolean isPresent() {
		return ((Optional<?>) this.getSupport()).isPresent();
	}
	
	/// {@inheritDoc}
	/// 
	/// @throws NoSuchElementException thrown if the underlying optional is empty
	@Override
	public JsonNode get() {
		Optional<?> asOpt = (Optional<?>) this.getSupport();
		
		if (asOpt.isPresent())
			return JsonNode.create(asOpt.get(), this.getValue());
		else
			throw new NoSuchElementException();
	}
	
	
	/// Factory method to create an optional node based on its support (an optional) and
	/// value.
	/// 
	/// @param support the Java object to tie to the node
	/// @param value the value to tie to the node
	/// @return the newly created node
	public static OptionalJsonNode createOptional(Optional<?> support, JsonValue value) {
		return new OptionalJsonNode(support, value);
	}
}
