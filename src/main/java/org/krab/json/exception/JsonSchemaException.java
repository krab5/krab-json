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
package org.krab.json.exception;

import org.krab.json.JsonValue;

/// This is exception is thrown when a JSON value does not have the
/// right "schema" (in XML terms), meaning that a value does not have
/// the right type or is missing something (array too short, object
/// missing key).
/// 
/// @author krab5
/// @version 1.0
public class JsonSchemaException extends Exception {

	/// Exception serial version number
	private static final long serialVersionUID = -4890154113622803296L;
	
	/// Create an exception based on a message.
	/// 
	/// @param message the message
	public JsonSchemaException(String message) {
		super(message);
	}
	
	/// Create an exception based on a message and a cause.
	/// 
	/// @param message the message
	/// @param cause the cause
	public JsonSchemaException(String message, Throwable cause) {
		super(message, cause);
	}
	
	/// Create an exception based on two sub-types of [JsonValue],
	/// typically to report a type mismatch issue.
	/// 
	/// @param klass1 the first class to be coerced
	/// @param klass2 the second class to be coerced (typically the expectation)
	public JsonSchemaException(Class<? extends JsonValue> klass1, Class<? extends JsonValue> klass2) {
		this("trying to coerce a value of type %s and a value of type %s"
				.formatted(klass1.getSimpleName(), klass2.getSimpleName()));
	}
	
	/// Create an exception based on two values with a possibly different
	/// dynamic class, causing a type mismatch problem.
	/// 
	/// @param value1 the first value which type was to be coerced
	/// @param value2 the second value which type was to be coerced
	public JsonSchemaException(JsonValue value1, JsonValue value2) {
		this(value1.getClass(), value2.getClass());
	}
	
	/// Create an exception based on a value to be coerced and an expected
	/// type it should coerce to, causing a type mismatch problem.
	/// 
	/// @param value1 the value which type should be compatible with `klass2`
	/// @param klass2 the type to which value should be castable to
	public JsonSchemaException(JsonValue value1, Class<? extends JsonValue> klass2) {
		this(value1.getClass(), klass2);
	}
}
