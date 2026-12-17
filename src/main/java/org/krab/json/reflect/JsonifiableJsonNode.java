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

import org.krab.json.JsonValue;
import org.krab.json.Jsonifiable;

/// Creates a node based on a [Jsonifiable][org.krab.json.Jsonifiable] object and its
/// associated JSON value. Since any class can be jsonifiable, there are no constraint on the
/// value.
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class JsonifiableJsonNode extends JsonNode {
	
	/// Create an instance from a [Jsonifiable][org.krab.json.Jsonifiable] support and its
	/// associated JSON value.
	/// 
	/// @param support the node's underlying Java object
	/// @param value the node's underlying JSON value
	private JsonifiableJsonNode(Jsonifiable support, JsonValue value) {
		super(NodeType.JSONIFIABLE, support, value);
	}
	
	
	/// Factory method for creating a node for a `Jsonifiable` object.
	/// 
	/// @param support the node's underlying `Jsonifiable` object
	/// @param value the node's underlying JSON value
	/// @return the newly created `Jsonifiable` node
	public static JsonifiableJsonNode createJsonifiable(Jsonifiable support, JsonValue value) {
		return new JsonifiableJsonNode(support, value);
	}
}
