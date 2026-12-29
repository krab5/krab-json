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

import org.krab.json.JsonValue;

/// Pre-implementation of [JsonValue][org.krab.json.JsonValue], to avoid
/// re-implementing the same methods over and over again.
/// 
/// @author krab5
/// @version 1.0
abstract class JsonValueImpl implements JsonValue {
	
	/// {@inheritDoc}
	@Override
	public boolean isNull() {
		return false;
	}
}
