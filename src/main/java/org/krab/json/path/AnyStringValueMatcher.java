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

/// A string matcher that matches any string, used for [ObjectPathFragment]s.
/// 
/// This matcher is associated with `*` in the concrete syntax.
/// 
/// @author krab5
/// @version 1.0
final class AnyStringValueMatcher extends StringValueMatcher {
	
	/// Construct the matcher.
	public AnyStringValueMatcher() {}

	/// {@inheritDoc}
	/// 
	/// Always return `true`.
	@Override
	public boolean matches(String input) {
		return true;
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		return "<any string>";
	}

}
