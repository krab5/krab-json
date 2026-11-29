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
package org.krab.json.path;

import org.krab.json.*;

/// Value matcher that matches any value of the specified type. This
/// is what is captured by syntax `*::<type>` (with the type part optional)
/// 
/// @author krab5
/// @version 1.0
final class AnyValueMatcher implements ValueMatcher {
	/// Expected type of the value to match
	private final FragmentType expectedType;
	
	/// Construct the matcher with the given expected type.
	/// 
	/// @param type expected type for the value
	public AnyValueMatcher(FragmentType type) {
		this.expectedType = type;
	}

	/// {@inheritDoc}
	/// 
	/// Matches the input if its type is consistent with the expected
	/// type.
	@Override
	public boolean matches(JsonValue value) {
		return switch (this.expectedType) {
			case NUMBER: yield (value instanceof JsonNumber);
			case BOOLEAN: yield (value instanceof JsonBoolean);
			case STRING: yield (value instanceof JsonString);
			case NULL: yield (value instanceof JsonNull);
			case ANY_TYPE: yield true;
		};
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return "<any value>" + (this.expectedType == FragmentType.ANY_TYPE ? "" 
				: "::" + this.expectedType.toString());
	}

}
