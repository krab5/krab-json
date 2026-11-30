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

/// Builder for creating JSON arrays ([JsonArray][org.krab.json.JsonArray] instances).
/// 
/// The building process consists in adding values. Adding an other array or an object 
/// can be done via
/// a functional interface "continuation", that serves the relevant builder to the user,
/// and is then used to build the resulting array/object after the user is done calling adding methods
/// on it. This allows a seamless building flow.
/// 
/// Note that arrays are ordered sequences. The class guarantees that the elements
/// of the resulting array are found _in the order they were added_.
/// 
/// As for most builders, calling any method _after_ the `build` method was called
/// will result in **undefined behavior**.
/// 
/// @author krab5
/// @version 1.0
public class JsonArrayBuilder {
	/// The array building continuation. This appears in the `addArray` methods in both
	/// the array builder and the [object builder][JsonObjectBuilder], and is used to
	/// interrupt the current stream of method for creating the array/object to create
	/// a sub-array.
	/// 
	/// This facilitates a quite elegant idiom for adding arrays, where the array is
	/// created "in place" rather than being built apart and then added to the parent
	/// value:
	/// ```java
	/// JsonArrayBuilder builder = ...;
	/// builder.addValue(95)
	///        .addArray(ab -> ab
	///        	   .addValue("abc")
	/// 		   .addValue(15)
	/// 		   .addValue(true))
	/// 	   .addValue("def")
	/// 	   .build();
	/// // Returns: [95, ["abc", 15, true], "def"]
	/// ```
	/// 
	@FunctionalInterface
	public static interface ContinueArrayBuilding {
		/// Perform the continuation, which passes an array builder to the 
		/// client method and retrieve the altered builder. The host then
		/// use the builder's [JsonArrayBuilder#build] method to actually create the array
		/// and add it to the host value.
		/// 
		/// @param builder the builder to be used to create the child array
		/// @return the altered array builder
		JsonArrayBuilder doContinue(JsonArrayBuilder builder);
	}
	
	
	/// JSON factory to be used when creating new elements
	private JsonFactory factory;
	
	/// The JSON array under construction
	private JsonArray array;
	
	
	/// Create a builder from the factory to be used for creating
	/// values (and the array itself).
	/// 
	/// @param factory the factory to use
	public JsonArrayBuilder(JsonFactory factory) {
		this.factory = factory;
		this.array = this.factory.createArray();
	}
	
	/// Perform the building of the array and return the result.
	/// 
	/// @return the array created by this builder
	public JsonArray build() {
		return this.array;
	}
	
	
	/// Add any JSON value directly to the array.
	/// 
	/// @param value the JSON value to be added
	/// @return this builder
	public JsonArrayBuilder add(JsonValue value) {
		this.array.add(value);
		return this;
	}
	
	/// Add an integer to the array, resulting in a [JsonNumber][org.krab.json.JsonNumber]
	/// to be added.
	/// 
	/// @param value the integer to be added
	/// @return this builder
	public JsonArrayBuilder add(int value) {
		this.array.add(this.factory.makeValue(value));
		return this;
	}
	
	/// Add a double to the array, resulting in a [JsonNumber][org.krab.json.JsonNumber]
	/// to be added.
	/// 
	/// @param value the double to be added
	/// @return this builder
	public JsonArrayBuilder add(double value) {
		this.array.add(this.factory.makeValue(value));
		return this;
	}
	
	/// Add a number to the array, resulting in a [JsonNumber][org.krab.json.JsonNumber]
	/// to be added.
	/// 
	/// @param value the number to be added
	/// @return this builder
	public JsonArrayBuilder add(Number value) {
		this.array.add(this.factory.makeValue(value));
		return this;
	}
	
	/// Add a boolean to the array, resulting in a [JsonBoolean][org.krab.json.JsonBoolean]
	/// to be added.
	/// 
	/// @param value the boolean to be added
	/// @return this builder
	public JsonArrayBuilder add(boolean value) {
		this.array.add(this.factory.makeValue(value));
		return this;
	}
	
	/// Add a string to the array, resulting in a [JsonString][org.krab.json.JsonString]
	/// to be added.
	/// 
	/// @param value the string to be added
	/// @return this builder
	public JsonArrayBuilder add(String value) {
		this.array.add(this.factory.makeValue(value));
		return this;
	}
	
	/// Add the null value to the array, resulting in a [JsonNull][org.krab.json.JsonNull]
	/// to be added
	/// 
	/// @return this builder
	public JsonArrayBuilder addNull() {
		this.array.add(this.factory.makeNull());
		return this;
	}
	
	
	/// Add an object (or rather, "initiate" the adding of an object) to the array using
	/// a [JsonObjectBuilder.ContinueObjectBuilding] continuation, i.e. a function that
	/// takes an [JsonObjectBuilder] as input and yields this builder, after being
	/// altered. The method `doContinue` is called on an internally constructed, fresh
	/// object builder, and the method `build()` is called on its result
	/// the result of which is what is added to the array.
	/// 
	/// @param cont continuation for creating the object to be added
	/// @return this builder
	public JsonArrayBuilder addObject(JsonObjectBuilder.ContinueObjectBuilding cont) {
		this.array.add(cont.doContinue(new JsonObjectBuilder(this.factory)).build());
		return this;
	}
	
	/// Add an array via the [ContinueArrayBuilding] continuation, which takes as input
	/// a `JsonArrayBuilder` and returns the altered builder. This method calls the 
	/// continuation with a fresh `JsonArrayBuilder`, and calls the method [#build()]
	/// on the value returned, which result is what is added to the array.
	/// 
	/// @param cont continuation for creating the array to be added
	/// @return this builder
	public JsonArrayBuilder addArray(ContinueArrayBuilding cont) {
		this.array.add(cont.doContinue(new JsonArrayBuilder(this.factory)).build());
		return this;
	}
}
