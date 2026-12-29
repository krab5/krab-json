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

import org.krab.json.JsonNull;
import org.krab.json.util.JsonVisitor;

/// This library's implementation of the [JsonNull][org.krab.json.JsonNull]
/// interface. Nothing crazy for this type really.
/// 
/// @author krab5
/// @version 1.0
class JsonNullImpl implements JsonNull {
	
	/// Default constructor.
	public JsonNullImpl() {}
	
	/// {@inheritDoc}
	@Override
	public <P> void accept(JsonVisitor<P> visitor, P param) throws Throwable {
		visitor.visitNull(param);
	}
	
	/// {@inheritDoc}
	@Override
	public boolean isNull() {
		return true;
	}

	/// {@inheritDoc}
	@Override
	public boolean equals(Object other) {
		return this == other || (other != null && other instanceof JsonNull);
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return "null";
	}
}
