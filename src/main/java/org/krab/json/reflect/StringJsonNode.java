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

import org.krab.json.JsonString;

/// This class represents a node containing a `String`, an associated with
/// a [JsonString][org.krab.json.JsonString].
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class StringJsonNode extends JsonNode {
	
	/// Construct an instance using the provided support (a string) and
	/// value (a JSON string).
	/// 
	/// @param support Java string to be tied in the node
	/// @param value JSON string to be tied in the node
	private StringJsonNode(String support, JsonString value) {
		super(NodeType.STRING, support, value);
	}
	
	
	/// Factory method for creating a node with the given support (a string)
	/// and value (a JSON string).
	/// 
	/// @param support Java string used to create the node
	/// @param value JSON string used to create the node
	/// @return the newly created node
	public static StringJsonNode createString(String support, JsonString value) {
		return new StringJsonNode(support, value);
	}
}
