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

import org.krab.json.*;

/// Builder for creating JSON objects ([JsonObject][org.krab.json.JsonObject] instances).
/// 
/// The building process consists in adding key-value pairs. Adding an other object or 
/// an array can be done via
/// a functional interface "continuation", that serves the relevant builder to the user,
/// and is then used to build the resulting object/array after the user is done calling adding methods
/// on it. This allows a seamless building flow.
/// 
/// Note that the specification of `JsonObject` requires the object's keys to be ordered.
/// This class guarantees that the keys are stored in the order they were added, reflected
/// by [JsonObject.keyList()][org.krab.json.JsonObject#keyList()].
/// 
/// As for most builders, calling any method _after_ the `build` method was called
/// will result in **undefined behavior**.
/// 
/// @author krab5
/// @version 1.0
public class JsonObjectBuilder {
	/// The object building continuation. This appears in the `addObject` methods in both
	/// the object builder and the [array builder][JsonArrayBuilder], and is used to
	/// interrupt the current stream of method for creating the array/object to create
	/// a "sub-object".
	/// 
	/// This facilitates a quite elegant idiom for adding objects, where the object is
	/// created "in place" rather than being built apart and then added to the parent
	/// value:
	/// ```java
	/// JsonArrayBuilder builder = ...;
	/// builder.addValue(null)
	///        .addObject(ob -> ob
	///        	   .addValue("key1", "value1")
	/// 		   .addValue("key2", 123)
	/// 		   .addValue("key3", false))
	/// 	   .addValue(17.9)
	/// 	   .build();
	/// // Returns: [null, { "key1" : "value1", "key2" : 123, "key3" : false }, 17.9]
	/// ```
	/// 
	@FunctionalInterface
	public static interface ContinueObjectBuilding {
		/// Perform the continuation, which passes an object builder to the 
		/// client method and retrieve the altered builder. The host then
		/// use the builder's [JsonObjectBuilder#build] method to actually create the object
		/// and add it to the host value.
		/// 
		/// @param builder the builder to be used to create the child object
		/// @return the altered object builder
		JsonObjectBuilder doContinue(JsonObjectBuilder builder);
	}
	
	
	/// JSON factory to be used when creating new elements
	private JsonFactory factory;
	
	/// The object being built
	private JsonObject object;
	
	
	/// Create a builder from the factory to be used for creating
	/// values (and the object itself).
	/// 
	/// @param factory the factory to use
	public JsonObjectBuilder(JsonFactory factory) {
		this.factory = factory;
		this.object = this.factory.createObject();
	}
	
	/// Perform the building of the object itself and return the result.
	/// 
	/// @return the object built by the builder
	public JsonObject build() {
		return this.object;
	}
	
	
	/// Add a key-value pair where the value is an integer, resulting in
	/// a [JsonNumber][org.krab.json.JsonNumber] being created and added
	/// to the object.
	/// 
	/// @param key the key associated with the value in the object
	/// @param value the value added to the object at the given key
	/// @return this builder
	public JsonObjectBuilder add(String key, int value) {
		this.object.add(key, this.factory.makeValue(value));
		return this;
	}
	
	/// Add a key-value pair where the value is a double, resulting in
	/// a [JsonNumber][org.krab.json.JsonNumber] being created and added
	/// to the object.
	/// 
	/// @param key the key associated with the value in the object
	/// @param value the value added to the object at the given key
	/// @return this builder
	public JsonObjectBuilder add(String key, double value) {
		this.object.add(key, this.factory.makeValue(value));
		return this;
	}
	
	/// Add a key-value pair where the value is a number, resulting in
	/// a [JsonNumber][org.krab.json.JsonNumber] being created and added
	/// to the object.
	/// 
	/// @param key the key associated with the value in the object
	/// @param value the value added to the object at the given key
	/// @return this builder
	public JsonObjectBuilder add(String key, Number value) {
		this.object.add(key, object);
		return this;
	}
	
	/// Add a key-value pair where the value is a boolean, resulting in
	/// a [JsonBoolean][org.krab.json.JsonBoolean] being created and added
	/// to the object.
	/// 
	/// @param key the key associated with the value in the object
	/// @param value the value added to the object at the given key
	/// @return this builder
	public JsonObjectBuilder add(String key, boolean value) {
		this.object.add(key, this.factory.makeValue(value));
		return this;
	}
	
	/// Add a key-value pair where the value is a string, resulting in
	/// a [JsonString][org.krab.json.JsonString] being created and added
	/// to the object.
	/// 
	/// @param key the key associated with the value in the object
	/// @param value the value added to the object at the given key
	/// @return this builder
	public JsonObjectBuilder add(String key, String value) {
		this.object.add(key, this.factory.makeValue(value));
		return this;
	}
	
	/// Add a key-value pair where the value is the null object, resulting in
	/// a [JsonNull][org.krab.json.JsonNull] being created and added
	/// to the object.
	/// 
	/// @param key the key associated with the null value in the object
	/// @return this builder
	public JsonObjectBuilder add(String key) {
		this.object.add(key, this.factory.makeNull());
		return this;
	}
	
	
	/// Add a key-value pair to the object, where the value is an object, built using
	/// a [ContinueObjectBuilding] continuation, i.e. a function that
	/// takes an `JsonObjectBuilder` as input and yields this builder, after being
	/// altered. The method `doContinue` is called on an internally constructed, fresh
	/// object builder, and the method [#build()] is called on its result
	/// the result of which is what is added to the object.
	/// 
	/// @param key the key associated to the value in this object
	/// @param cont continuation for creating the object to be added
	/// @return this builder
	public JsonObjectBuilder addObject(String key, ContinueObjectBuilding cont) {
		this.object.add(key, cont.doContinue(new JsonObjectBuilder(factory)).build());
		return this;
	}
	
	/// Add a key-value pair where the value is an array, built through the 
	/// [JsonArrayBuilder.ContinueArrayBuilding] continuation, which takes as input
	/// a [JsonArrayBuilder] and returns the altered builder. This method calls the 
	/// continuation with a fresh `JsonArrayBuilder`, and calls the method `build()`
	/// on the value returned, which result is what is added to the object.
	/// 
	/// @param key the key associated to the value in this object
	/// @param cont continuation for creating the array to be added
	/// @return this builder
	public JsonObjectBuilder addArray(String key, JsonArrayBuilder.ContinueArrayBuilding cont) {
		this.object.add(key, cont.doContinue(new JsonArrayBuilder(factory)).build());
		return this;
	}
}
