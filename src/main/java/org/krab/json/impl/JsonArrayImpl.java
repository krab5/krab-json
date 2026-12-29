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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.krab.json.JsonArray;
import org.krab.json.JsonValue;
import org.krab.json.util.JsonVisitor;

/// This lib's implementation of [JsonArray][org.krab.json.JsonArray]. Values
/// are stored in a classic [ArrayList][java.util.ArrayList], providing O(1)
/// access, in particular.
/// 
/// @author krab5
/// @version 1.0
class JsonArrayImpl extends JsonValueImpl implements JsonArray {
	/// Array's content
	private List<JsonValue> content = new ArrayList<>();
	
	/// Construct an empty JSON array
	public JsonArrayImpl() {}
	
	/// Construct a JSON array and populate it using the given
	/// collection. Elements are added to the array in order they
	/// appear with the collection's iterator.
	/// 
	/// @param content content to add to the array
	public JsonArrayImpl(Collection<? extends JsonValue> content) {
		this.content.addAll(content);
	}
	
	/// {@inheritDoc}
	@Override
	public int getSize() {
		return this.content.size();
	}
	
	/// Retrieve the i-th element in the array.
	/// 
	/// If the index is out of bound, return an instance of [JsonNull][org.krab.json.JsonNull]
	/// rather than throwing an exception.
	/// 
	/// @param i index to look for in the array
	/// @return element at the i-th position if 0 &leq; i &leq; size, or [JsonNull][org.krab.json.JsonNull] otherwise
	@Override
	public JsonValue get(int i) {
		if (i < 0 || i >= this.content.size())
			return new JsonNullImpl();
		else
			return this.content.get(i);
	}
	
	/// {@inheritDoc}
	@Override
	public void add(JsonValue value) {
		this.content.add(value);
	}
	
	/// {@inheritDoc}
	@Override
	public <P> void accept(JsonVisitor<P> visitor, P param) throws Throwable {
		visitor.visitArray(param);
		for (JsonValue value : this.content)
			value.accept(visitor, param);
		visitor.visitEndArray(param);
	}
	
	/// {@inheritDoc}
	@Override
	public boolean equals(Object other) {
		return this == other || (other != null && other instanceof JsonArray arr &&
				this.equals(arr));
	}
	
	/// Redefinition of [Object#equals] specialized for a parameter of
	/// type [JsonArray][org.krab.json.JsonArray]. Two JSON arrays are equal
	/// iff they have the same size and if they have equal value for each
	/// relevant index. Value equality is tested using `equals` as well.
	/// 
	/// @param other the other JSON array to compare with
	/// @return true iff this and other are semantically equal
	public boolean equals(JsonArray other) {
		boolean result = other.getSize() == this.getSize();
		
		for (int i = 0; i < this.getSize() && result; i++)
			result = result && (this.get(i).equals(other.get(i)));
		
		return result;
	}
	
	/// {@inheritDoc}
	/// 
	/// The result looks like a JSON array (`[v1, v2, ...]`).
	@Override
	public String toString() {
		return "[" + this.content.stream().map(JsonValue::toString).collect(Collectors.joining(", ")) + "]";
	}
	
	/// {@inheritDoc}
	@Override
	public Iterator<JsonValue> iterator() {
		return this.content.iterator();
	}
}
