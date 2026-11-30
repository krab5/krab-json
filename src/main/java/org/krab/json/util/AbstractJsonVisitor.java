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
package org.krab.json.util;

/// Adapter for [JsonVisitor] that provides an empty implementation
/// for every method; this allows subclasses to define only the methods
/// relevant to their specific features.
/// 
/// @param <P> the type of the parameter passe along each method
/// 
/// @author krab5
/// @version 1.0
public abstract class AbstractJsonVisitor<P> implements JsonVisitor<P> {
	
	/// Default constructor.
	public AbstractJsonVisitor() {}

	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitValue(P param, String value) {}

	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitValue(P param, Number value) {}

	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitValue(P param, boolean value) {}

	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitKey(P param, String key) {}

	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitObject(P param) {}
	
	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitEndObject(P param) {}

	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitArray(P param) {}
	
	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitEndArray(P param) {}

	/// {@inheritDoc}
	/// 
	/// The default implementation is empty.
	@Override
	public void visitNull(P param) {}

}
