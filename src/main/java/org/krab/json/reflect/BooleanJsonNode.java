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

import org.krab.json.JsonBoolean;

/// This class defines a JSON boolean tied to a Java boolean object.
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class BooleanJsonNode extends JsonNode {

	/// Create an instance from a `Boolean` object and a [JsonBoolean][org.krab.json.JsonBoolean]
	/// JSON value.
	/// 
	/// @param support the underlying object for the node (a `Boolean`)
	/// @param value the underlying JSON object (a JSON boolean) 
	private BooleanJsonNode(Boolean support, JsonBoolean value) {
		super(NodeType.BOOLEAN, support, value);
	}

	
	/// Factory method for creating a boolean node.
	/// 
	/// @param support the underlying boolean Java object
	/// @param value the underlying boolean JSON value
	/// @return the node tying the support and the value
	public static BooleanJsonNode createBoolean(Boolean support, JsonBoolean value) {
		return new BooleanJsonNode(support, value);
	}
}
