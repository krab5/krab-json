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
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.krab.json.JsonObject;
import org.krab.json.JsonValue;
import org.krab.json.util.JsonVisitor;

/// This lib's implementation of the [JsonObject][org.krab.json.JsonObject]
/// interface. Objects are made of key-value pairs, which in this case are
/// stored using a standard [Map][java.util.Map] attribute. In addition, keys
/// are stored in a list to fulfill the specification's rule of canonicity.
/// 
/// @author krab5
/// @version 1.0
class JsonObjectImpl extends JsonValueImpl implements JsonObject {
	/// The content of the object as a map with string keys and [JsonValue][org.krab.json.JsonValue]
	/// values
	private Map<String, JsonValue> content = new HashMap<>();
	
	/// List containing the keys of the object, in order of addition
	private List<String> keyOrder = new ArrayList<>();
	
	
	/// Construct an empty object.
	public JsonObjectImpl() {}
	
	/// Construct an object and add to it the given key-value pairs, provided
	/// as a map construct. Keys are added in the order established by
	/// `content.keySet().iterator()`. Note that the input is _copied_
	/// into the object content, which means that putting values in `content`
	/// after calling this constructor will NOT alter this object's content.
	/// 
	/// @param content key-value pairs to be added to this object
	public JsonObjectImpl(Map<String, ? extends JsonValue> content) {
		this.content.putAll(content);
		this.keyOrder.addAll(content.keySet());
	}
	
	/// {@inheritDoc}
	@Override
	public boolean has(String key) {
		return this.content.containsKey(key);
	}
	
	/// {@inheritDoc}
	/// 
	/// This implementation is in O(1) thanks to its key-value storing being
	/// map-based.
	@Override
	public JsonValue get(String key) {
		if (this.content.containsKey(key))
			return this.content.get(key);
		else
			return new JsonNullImpl();
	}
	
	/// {@inheritDoc}
	/// 
	/// The returned list is a copy of the object's actual key list, obtained
	/// using [List.copyOf][java.util.List#copyOf]. This is to avoid encapsulation
	/// violations.
	@Override
	public List<String> keyList() {
		return List.copyOf(this.keyOrder);
	}
	
	/// {@inheritDoc}
	@Override
	public void add(String key, JsonValue value) {
		if (!this.content.containsKey(key))
			this.keyOrder.add(key);
		this.content.put(key, value);
	}
	
	/// {@inheritDoc}
	@Override
	public <P> void accept(JsonVisitor<P> visitor, P param) throws Throwable {
		visitor.visitObject(param);
		for (String key : this.keyOrder) {
			visitor.visitKey(param, key);
			this.content.get(key).accept(visitor, param);
		}
		visitor.visitEndObject(param);
	}
	
	/// {@inheritDoc}
	/// 
	/// Two JSON objects are equal iff they contain exactly the same keys (not
	/// necessarily in the same order), and the value associated to the same
	/// key are themselves equal.
	@Override
	public boolean equals(Object other) {
		return this == other || (other != null && other instanceof JsonObject obj &&
				this.equals(obj));
	}
	
	/// Equality specialization for when the other object is a JSON object.
	/// This method is called by the more general [#equals] method, and assumes
	/// that the object is not null.
	/// 
	/// @param other the other JSON object
	/// @return true iff this and the object are semantically equivalent.
	public boolean equals(JsonObject other) {
		boolean result = true;
		
		for (String key1 : this.keyList())
			result = result && (this.get(key1).equals(other.get(key1)));
		for (String key2 : other.keyList())
			result = result && (this.get(key2).equals(other.get(key2)));
		
		return result;
	}
	
	/// {@inheritDoc}
	/// 
	/// The resulting string is a one-liner with standard spacing (`:`
	/// surrounded by spaces, `,` and `}` with a space right before it,
	/// `{` with a space right after it). Strings are put in between
	/// double quotes (`"`).
	/// 
	/// The result should be parse-able by the library's default parser.
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("{ ");
		
		Iterator<String> it = this.keyOrder.iterator();
		while (it.hasNext()) {
			String key = it.next();
			builder.append('"');
			builder.append(key);
			builder.append('"');
			builder.append(" : ");
			builder.append(this.get(key).toString());
			if (it.hasNext())
				builder.append(", ");
		}
		
		builder.append(" }");
		return builder.toString();
	}
}
