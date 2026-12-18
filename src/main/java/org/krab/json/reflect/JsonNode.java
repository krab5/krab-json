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

import java.util.List;
import java.util.Optional;

import org.krab.json.*;
import org.krab.json.exception.JsonSchemaException;

/// This class is the main entry point to the JSON reflection API; it represents a _node_,
/// which is essentially a JSON value and an object (or _support_) that are tied together.
/// 
/// This API is to be used with the annotation system (at runtime).
/// The idea is that one can "walk" into the support by browsing through the JSON values,
/// closely weaving an object and a JSON value. For instance, using a key moves
/// into the tied record's corresponding field, using an index moves into the
/// corresponding list/array element, etc. When the operation is not possible, a
/// [JsonSchemaException][org.krab.json.exception.JsonSchemaException] is thrown
/// 
/// Depending on the nature of
/// the support/value, a node can be of a number of types. This class is the base
/// for these types (which are inaccessible on purpose).
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
public abstract sealed class JsonNode permits ArrayJsonNode, BooleanJsonNode, EnumJsonNode,
		JsonifiableJsonNode, NumberJsonNode, ObjectJsonNode, OptionalJsonNode, StringJsonNode {
	/// This node's type. This should be used as much as possible in place of using `instanceof` on the node's
	/// support. The value of the enum gives information on both the underlying Java object and the
	/// underlying JSON object.
	public static enum NodeType {
		/// This literal is associated with _boolean_ nodes. The underlying support of such nodes is of type [Boolean]
		/// and the  underlying value is of type [JsonBoolean][org.krab.json.JsonBoolean].
		BOOLEAN,
		/// This literal is associated with _number_ nodes. The underlying support of such nodes is of type [Number] or 
		/// a subclass of it, and the underlying value is of type [JsonNumber][org.krab.json.JsonNumber].
		NUMBER,
		/// This literal is associated with _string_ nodes. The underlying support of such nodes is of type [String] and
		/// the underlying value is of type [JsonString][org.krab.json.JsonString].
		STRING,
		/// This literal is associated with _array_ nodes. The underlying support of such nodes is an array or a list 
		/// and the underlying value is of type [JsonArray][org.krab.json.JsonArray].
		ARRAY,
		/// This literal is associated with _object_ nodes. The underlying support of such nodes is an instance of
		/// a _record type_ implementing [Jsonifiable][org.krab.json.Jsonifiable], such that that record's components
		/// may be visited by using the associated JSON keys. The underlying value is of type
		/// [JsonObject][org.krab.json.JsonObject].
		OBJECT,
		/// This literal is associated with _enum_ nodes. The underlying support of such nodes is an enum literal,
		/// and the underlying value may be either a [JsonString][org.krab.json.JsonString] or a
		/// [JsonNumber][org.krab.json.JsonNumber], depending on how the field was configured.
		ENUM,
		/// This literal is associated with _jsonifiable_ nodes, which are generic nodes where the support implements
		/// [Jsonifiable][org.krab.json.Jsonifiable] but is not a record. The underlying support is thus a
		/// `Jsonifiable` object, while the underlying value is any [JsonValue][org.krab.json.JsonValue].
		JSONIFIABLE,
		/// This literal is associated with _optional_ fields in records, typically associated with a potentially
		/// absent key in an object. This is a convenient addition that makes it possible to "transmit the node"
		/// through the optional.
		OPTIONAL
	}
	
	/// This node's type
	private final NodeType nodeType;
	/// This node's support, i.e. the Java object tied to the node
	private Object support;
	/// This node's value, i.e. the JSON value tied to the node
	private JsonValue value;
	
	
	/// Create a node from its type, its support (underlying Java object) and its
	/// value (underlying JSON value). This constructor cannot be called, the
	/// factory method [#create(Object, JsonValue)] must be used to create instances.
	/// 
	/// @param nodeType the node's type
	/// @param support the node's underlying Java object
	/// @param value the node's underlying JSON value
	protected JsonNode(NodeType nodeType, Object support, JsonValue value) {
		this.nodeType = nodeType;
		this.support = support;
		this.value = value;
	}
	
	
	/// Get this node's type. It is probably a good idea to use this method
	/// rather than using `instanceof` on the value or the support.
	/// 
	/// @return this node's type
	public final NodeType getNodeType() {
		return this.nodeType;
	}
	
	/// Get this node's underlying support, i.e. the Java object tied to this node.
	/// This version of the method returns a plain object, which may be safely (in theory) cast
	/// according to this node's type.
	/// 
	/// Be aware that the direct reference to the class's underlying attribute is returned,
	/// which means it may be altered outside of the class if it is mutable. This is especially
	/// an issue for collection objects (maybe you should use a [proxy][java.util.Collections#unmodifiableList(List)]
	/// to avoid potentially disastrous consequences).
	/// 
	/// @return thus node's underlying Java object
	public final Object getSupport() {
		return this.support;
	}
	
	/// Get this node's underlying support, i.e. the Java object tied to this node.
	/// This version of the method casts the underlying support to the given class (under
	/// the condition that such cast is possible). This method is a simple yet convenient wrapper, aimed
	/// at chaining `get` methods and finishing with a casting `getSupport`.
	/// 
	/// @param <T> type to cast the support to
	/// @param klass the class to which the support shall be converted
	/// @return the underlying object, cast to the provided class
	@SuppressWarnings("unchecked")
	public final <T> T getSupport(Class<? extends T> klass) {
		if (this.support.getClass().isAssignableFrom(klass))
			return (T) this.support;
		throw new ClassCastException("cannot cast " + this.support.getClass() + " into " + klass);
	}
	
	/// Get this node's underlying value, i.e. the JSON element tied to this node.
	/// This version of the method returns a general JSON value, which concrete type
	/// depends on the internal node representation (and thus on the node type).
	/// 
	/// @return the underlying JSON value
	public final JsonValue getValue() {
		return this.value;
	}
	
	/// Get this node's underlying value, i.e. the JSON element tied to this node.
	/// This version of the method specifies the type of JSON value expected; this
	/// is the "safe" version, that throws [JsonSchemaException][org.krab.json.exception.JsonSchemaException]
	/// if the type is incompatible.
	/// 
	/// @param <T> type to cast the value to
	/// @param klass the expected class of the underlying JSON value
	/// @return the node's underlying JSON value, cast as the given type
	/// @throws JsonSchemaException thrown if the underlying JSON value cannot be cast to the given type
	public final <T extends JsonValue> T getValue(Class<? extends T> klass) 
			throws JsonSchemaException {
		return Json.valueAs(this.value, klass);
	}
	
	/// Get the key list of the node if it represents a JSON object. Throws and exception
	/// otherwise
	/// 
	/// @return this (object) node's list of keys
	/// @throws JsonSchemaException thrown if the underlying value is not a JSON object
	public List<String> keyList() throws JsonSchemaException {
		throw new JsonSchemaException("this node is not an object");
	}
	
	/// Get the node which value corresponds to the given key, if the underlying
	/// JSON value is a JSON object. Throws an exception otherwise.
	/// 
	/// @param key the key to retrieve
	/// @return the node which value is associated with the key in the underlying object
	/// @throws JsonSchemaException thrown if the underlying value is not a JSON object
	public JsonNode get(String key) throws JsonSchemaException {
		throw new JsonSchemaException("this node is not an object");
	}
	
	/// Get the size of the node's collection if the underlying value is a JSON array.
	/// Throws an exception otherwise.
	/// 
	/// @return the node's underlying array/collection size
	/// @throws JsonSchemaException thrown if the underlying value is not a JSON array
	public int getSize() throws JsonSchemaException {
		throw new JsonSchemaException("this nod is not an array");
	}
	
	/// Get the node which index corresponds to the given integer, if the
	/// underlying JSON value is a JSON array. Throws an exception otherwise
	/// 
	/// @param i index of the element to retrieve
	/// @return the node which value is associated with the index in the underlying array
	/// @throws JsonSchemaException thrown if the underlying value is not a JSON array
	public JsonNode get(int i) throws JsonSchemaException {
		throw new JsonSchemaException("this node is not an array");
	}
	
	/// Test if the node's content is "present". If the node is an optional, this
	/// is equivalent to calling [java.util.Optional#isPresent()] on the support.
	/// Otherwise, it returns true iff the support is not null.
	/// 
	/// @return true if the optional is present or if the support is not null 
	public boolean isPresent() {
		return this.support != null;
	}
	
	/// Retrieve the node contained in this node, if this node is an optional.
	/// If the node is not an optional, throws an exception.
	/// 
	/// @return the node contained in this node, if the latter is optional
	/// @throws JsonSchemaException thrown if the node is not an optional
	public JsonNode get() throws JsonSchemaException {
		throw new JsonSchemaException("this element is not an optional");
	}
	
	/// Create a node from its support and value. This method is the main
	/// entry point to the API; it effectively ties a Java object and a JSON value
	/// in a node, depending on these two's (dynamic) type.
	/// 
	/// @param support the Java object to be contained in the node
	/// @param value the JSON value to be contained in the node
	/// @return the node tying `support` and `value`
	/// @throws IllegalArgumentException if the support and the value are incompatible (e.g.,
	/// 		support is a boolean but value is not a JSON boolean, etc.)
	public static JsonNode create(Object support, JsonValue value) {
		if (support instanceof Optional opt) {
			return OptionalJsonNode.createOptional(opt, value);
		} else if (support instanceof List || support.getClass().isArray()) {
			if (value instanceof JsonArray arr)
				return ArrayJsonNode.createArray(support, arr);
			else
				throw new IllegalArgumentException(
						"attempting to map a collection or an array to a non-array JSON value");
		} else if (support instanceof String str) {
			if (value instanceof JsonString jstr)
				return StringJsonNode.createString(str, jstr);
			else
				throw new IllegalArgumentException(
						"cannot map a String object to a non-string JSON value");
		} else if (support instanceof Number num) {
			if (value instanceof JsonNumber jnum)
				return NumberJsonNode.createNumber(num, jnum);
			else
				throw new IllegalArgumentException(
						"cannot map a Number object to a non-number JSON value");
		} else if (support instanceof Boolean bool) {
			if (value instanceof JsonBoolean jbool)
				return BooleanJsonNode.createBoolean(bool, jbool);
			else
				throw new IllegalArgumentException(
						"cannot map a Boolean object to a non-boolean JSON value");
		} else if (support instanceof Jsonifiable jsonifiable) {
			if (value instanceof JsonObject obj)
				return ObjectJsonNode.createObject(jsonifiable, obj);
			else
				return JsonifiableJsonNode.createJsonifiable(jsonifiable, value);
		} else if (support instanceof Enum<?>) {
			if (value instanceof JsonNumber || value instanceof JsonString)
				return EnumJsonNode.createEnum(support, value);
			else
				throw new IllegalArgumentException(
						"cannot map an enum to a JSON value that is neither a String nor a Number");
		}
		throw new IllegalArgumentException("input support is not supported by the reflection API");
	}
	
	/// Create a node from a [Jsonifiable][org.krab.json.Jsonifiable] object and a factory.
	/// The result of calling [toJson][org.krab.json.Jsonifiable#toJson(JsonFactory)] with the
	/// provided factory is used as the value (and the object is used as the support).
	/// 
	/// @param jsonifiable object making up the node
	/// @param factory JSON factory to be used for making the associated value of the node
	/// @return the newly created node
	public static JsonNode create(Jsonifiable jsonifiable, JsonFactory factory) {
		return create(jsonifiable, jsonifiable.toJson(factory));
	}
}
