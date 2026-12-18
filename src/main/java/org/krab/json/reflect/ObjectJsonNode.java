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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.krab.json.*;
import org.krab.json.annotation.JsonField;
import org.krab.json.exception.JsonSchemaException;

/// This class represents a node consisting of a Java object and a JSON object.
/// The crux here is that the Java object is typically a [@JsonRecord][org.krab.json.annotation.JsonRecord],
/// and the JSON object's keys are mapped to the record's components, making it possible
/// to "browse" through the object.
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
final class ObjectJsonNode extends JsonNode {
	/// Class representing a key-record component association.
	/// This is typically used to access to a sub-node of an
	/// object using the key of its JSON value.
	private static class FieldPair {
		/// The record component (reflexive)
		public final RecordComponent field;
		/// The component's JSON name (as given in the [@JsonField][org.krab.json.annotation.JsonField]
		/// annotation)
		public final String jsonName;
		
		/// Construct a key-component pair.
		/// 
		/// @param field the record component to be associated with
		/// @param jsonName the key in the JSON object corresponding to that field
		public FieldPair(RecordComponent field, String jsonName) {
			this.field = field;
			this.jsonName = jsonName;
		}
	}
	
	
	/// List of key-record component associations
	private List<FieldPair> fields = new ArrayList<>();
	
	
	/// Create an object node from the list of its fields, the underlying Java
	/// `Jsonifiable` object and the JSON value (which is an object in this case).
	/// 
	/// @param fields list of the object's fields, both in the Java sense and in the JSON sense
	/// @param object the Java object to tie to this node
	/// @param jsonObject the JSON object to tie to this node
	private ObjectJsonNode(List<FieldPair> fields, Jsonifiable object, JsonObject jsonObject) {
		super(NodeType.OBJECT, object, jsonObject);
		this.fields.addAll(fields);
	}
	
	/// {@inheritDoc}
	@Override
	public List<String> keyList() throws JsonSchemaException {
		return this.getValue(JsonObject.class).keyList();
	}
	
	/// {@inheritDoc}
	/// 
	/// If the key exists, the node being returned corresponds to the one tying
	/// the value of the field with that of the key in the JSON object.
	/// If the key does not exist, this will throw an exception.
	@Override
	public JsonNode get(String jsonName) throws JsonSchemaException {
		Optional<JsonNode> result = Optional.empty();
		
		try {
			for (FieldPair fp : this.fields) {
				if (fp.jsonName.equals(jsonName) && ((JsonObject) this.getValue()).has(jsonName)) {
					Method m = fp.field.getAccessor();
					Object next = m.invoke(this.getSupport());
					JsonValue jsonNext = ((JsonObject) this.getValue()).get(jsonName);
					result = Optional.of(JsonNode.create(next, jsonNext));
				}
			}
		} catch (IllegalAccessException e) {
			throw new RuntimeException("something went horribly wrong; the record seems to have an inaccessible field", e);
		} catch (InvocationTargetException e) {
			throw new RuntimeException("something went wrong; call to a record's getter threw an exception", e);
		}
		
		if (result.isPresent())
			return result.get();
		else
			throw new JsonSchemaException("key '" + jsonName + "' unfound in the object");
	}
	
	
	/// Factory method for creating an object node, based on the support and
	/// the JSON value.
	/// 
	/// @param object the Java object to tie to the node
	/// @param value the JSON object to tie to the node
	/// @return the newly create object node
	public static ObjectJsonNode createObject(Jsonifiable object, JsonObject value) {
		Class<?> klass = object.getClass();
		List<FieldPair> fields = new ArrayList<>();
		
		for (RecordComponent rc : klass.getRecordComponents()) {
			JsonField jsonField = rc.getAnnotation(JsonField.class);
			if (jsonField != null)
				fields.add(new FieldPair(rc, jsonField.value()));
		}
		
		return new ObjectJsonNode(fields, object, value);
	}
}
