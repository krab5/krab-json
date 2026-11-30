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

/// Specifies a visitor for JSON values, with the given parameter.
/// 
/// The visitor is quite "normal", save for the fact that two
/// methods exist for array and object: a begin one and and ending
/// one. This enable richer behaviors.
/// 
/// @param <P> type of the parameters to be handled by the visitor
///            architecture
/// 
/// @author krab5
/// @version 1.0
public interface JsonVisitor<P> {
	/// Visit a string value ([JsonString][org.krab.json.JsonString]).
	/// 
	/// @param param the parameter passed through calls
	/// @param value string of the JSON value being visited
	/// @throws Throwable to allow some flexibility when defining visitors
	void visitValue(P param, String value) throws Throwable;
	
	/// Visit a number value ([JsonNumber][org.krab.json.JsonNumber]).
	/// 
	/// @param param the parameter passed through calls
	/// @param value number of the JSON value being visited
	/// @throws Throwable to allow some flexibility when defining visitors
	void visitValue(P param, Number value) throws Throwable;
	
	/// Visit a boolean value ([JsonBoolean][org.krab.json.JsonBoolean]).
	/// 
	/// @param param the parameter passed through calls
	/// @param value boolean of the JSON value being visited
	/// @throws Throwable to allow some flexibility when defining visitors
	void visitValue(P param, boolean value) throws Throwable;
	
	
	/// Visit a key in an object.
	/// 
	/// @param param the parameter passed through calls
	/// @param key the key being visited
	/// @throws Throwable to allow some flexibility when defining visitors
	void visitKey(P param, String key) throws Throwable;
	
	
	/// Visit an object, or rather start visiting it. This method
	/// is called when accessing a [JsonObject][org.krab.json.JsonObject],
	/// right before anything regarding its content. The end of the object
	/// is marked by a call to [#visitEndObject].
	/// 
	/// @param param the parameter passed through calls
	/// @throws Throwable to allow some flexibility when defining visitors
	void visitObject(P param) throws Throwable;
	
	/// Visit the end of the object; this is called after everything in the
	/// object was processed.
	/// 
	/// @param param the parameter passed through calls
	/// @throws Throwable to allow some flexibility when defining visitors
	void visitEndObject(P param) throws Throwable;
	
	
	/// Start visiting an array. This method is called when accessing a
	/// [JsonArray][org.krab.json.JsonArray], right before any of its 
	/// values is visited. The end of the array is marked by a call to
	/// [#visitEndArray].
	/// 
	/// @param param the parameter passed through calls
	/// @throws Throwable to allow some flexibility when defining visitors
	void visitArray(P param) throws Throwable;
	
	/// Visit the end of the array; this is called after every value was
	/// processed.
	/// 
	/// @param param the parameter passed through calls
	/// @throws Throwable to allow some flexibility when definition visitors
	void visitEndArray(P param) throws Throwable;
	
	
	/// Visit the `null` value, corresponding to a value of type [JsonNull][org.krab.json.JsonNull].
	/// 
	/// @param param the parameter passed through calls
	/// @throws Throwable to allow some flexibility when definition visitors
	void visitNull(P param) throws Throwable;
}
