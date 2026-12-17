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

/// This class defines a node tying an Java enum value with a JSON value.
/// Said value may be either a string or a number, depending on how the associated
/// field was configured.
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class EnumJsonNode extends JsonNode {

	/// Create an instance from the enum value and the associated JSON value (a string or a number).
	/// 
	/// @param support the underlying Java object of the node
	/// @param value the underlying JSON value of the node
	private EnumJsonNode(Object support, JsonValue value) {
		super(NodeType.ENUM, support, value);
	}
	
	
	/// Factory method for creating an enum node.
	/// 
	/// @param support the node's underlying Java object (an enum literal, presumably)
	/// @param value the node's underlying JSON value (a string or a number)
	/// @return the newly created node
	public static EnumJsonNode createEnum(Object support, JsonValue value) {
		return new EnumJsonNode(support, value);
	}
}
