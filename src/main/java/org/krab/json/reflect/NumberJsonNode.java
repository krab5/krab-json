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

import org.krab.json.JsonNumber;

/// This class defines a JSON value tied to a [Number].
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class NumberJsonNode extends JsonNode {
	/// Create an instance from the provided support (a number) and
	/// value (a JSON number).
	/// 
	/// @param support the Java number tied to the node
	/// @param value the JSON number tied to the node
	private NumberJsonNode(Number support, JsonNumber value) {
		super(NodeType.NUMBER, support, value);
	}
	
	
	/// Factory method for constructing a number node.
	/// 
	/// @param support number Java object tied to the node
	/// @param value number JSON value tied to the node
	/// @return the newly created node
	public static NumberJsonNode createNumber(Number support, JsonNumber value) {
		return new NumberJsonNode(support, value);
	}
}
