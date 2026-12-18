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

import java.util.List;

import org.krab.json.*;
import org.krab.json.exception.JsonSchemaException;

/// This class defines a JSON value tied to an "array-like" Java object. Said
/// object can be a list or an actual array.
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class ArrayJsonNode extends JsonNode {
	
	/// Create an instance with the support object and associated JSON array
	/// 
	/// @param support this node's support object
	/// @param jsonValue this node's associated JSON value
	private ArrayJsonNode(Object support, JsonArray jsonValue) {
		super(NodeType.ARRAY, support, jsonValue);
	}
	
	/// {@inheritDoc}
	@Override
	public int getSize() throws JsonSchemaException {
		return this.getValue(JsonArray.class).getSize();
	}
	
	/// {@inheritDoc}
	/// 
	/// This method checks on-the-fly if the support object is a
	/// list or an array, and if the given index is in bounds.
	/// 
	/// This does not throw [JsonSchemaException][org.krab.json.exception.JsonSchemaException]
	/// as the value is already coerced to a JSON array.
	/// 
	/// @throws IllegalStateException thrown if the support's type is not compatible with
	///         an array (not a list or an array)
	/// @throws IndexOutOfBoundsException thrown if the index is outside the array's bounds
	@Override
	public JsonNode get(int i) throws JsonSchemaException {
		if (0 <= i && i < ((JsonArray) this.getValue()).getSize()) {
			if (this.getSupport().getClass().isArray()) {
				Object[] arr = (Object[]) this.getSupport();
				return JsonNode.create(arr[i], ((JsonArray) this.getValue()).get(i));
			} else if (this.getSupport() instanceof List l) {
				return JsonNode.create(l.get(i), ((JsonArray) this.getValue()).get(i));
			} else {
				throw new IllegalStateException("this value's support is not compatible with the reflective features");
			}
		}
		
		throw new IndexOutOfBoundsException();
	}
	
	
	/// Create an instance from the given support and value.
	/// 
	/// @param support the node's support object
	/// @param value the node's JSON array value
	/// @return the constructed array node
	public static ArrayJsonNode createArray(Object support, JsonArray value) {
		return new ArrayJsonNode(support, value);
	}
	
}
