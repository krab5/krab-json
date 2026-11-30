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
package org.krab.json.annotation.processor.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;
import java.util.function.Function;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.PackageElement;
import javax.lang.model.type.PrimitiveType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.krab.json.JsonBoolean;
import org.krab.json.JsonNumber;
import org.krab.json.JsonString;
import org.krab.json.JsonValue;
import org.krab.json.annotation.processor.builder.FileBuilder;
import org.krab.json.annotation.processor.builder.MethodBuilder;

/// Represents a "scalar" type, or primitive type + big numbers + [String]. Only
/// the following primitive types are accepted by the annotation processor:
///  - integral types: `byte`, `short`, `int`, `long` + their boxed counterparts
///  - decimal types: `float`, `double` + their boxed counterparts
///  - big number types: [BigInteger][java.math.BigInteger] and [BigDecimal][java.math.BigDecimal]
///  - `boolean` and its boxed counterpart
///  - `String`
/// 
/// This covers everything accepted by the JSON standard. Note that `char`/`Character`
/// is NOT supported.
/// 
/// @author krab5
/// @version 1.0
public final class ScalarType extends FieldType {
	/// The adequate JSON type for this field type, either [JsonBoolean][org.krab.json.JsonBoolean],
	/// [JsonString][org.krab.json.JsonString] or [JsonNumber][org.krab.json.JsonNumber].
	private final Class<? extends JsonValue> jsonType;
	
	/// Construct a scalar type based on its type. This constructor cannot
	/// be used by the user, who should use [#tryMaking] instead.
	/// 
	/// @param env the processing environment in which the field is being processed
	/// @param sourceType the Java type being processed
	/// @param jsonType the JSON type most adapted for the source type
	private ScalarType(ProcessingEnvironment env, TypeMirror sourceType, Class<? extends JsonValue> jsonType) {
		super(env, sourceType);
		this.jsonType = jsonType;
	}
	
	/// Returns the boxed type equivalent of this type. If the type is
	/// not primitive, returns it as is.
	/// 
	/// @return boxed type corresponding to this instance's Java type
	public String boxedType() {
		if (this.type.getKind() == TypeKind.DECLARED)
			return this.type.toString();
		else
			return this.env.getTypeUtils().boxedClass((PrimitiveType) this.type).toString();
	}
	
	/// {@inheritDoc}
	/// 
	/// No import is added by this field type.
	@Override
	public void addImports(FileBuilder builder, PackageElement currentPackage) {
		if (this.isBigInt())
			builder.addImport(BigInteger.class.getCanonicalName());
		if (this.isBigDecimal())
			builder.addImport(BigDecimal.class.getCanonicalName());
	}
	
	/// {@inheritDoc}
	/// 
	/// The generated code coerces the source to the requested [JsonValue][org.krab.json.JsonValue] sub-type
	/// and gets its value. Compatibility is checked by [Json.asValue][org.krab.json.Json#valueAs].
	/// 
	/// For boxed types an instance is created explicitly (with `new`). For big numbers, an `instanceof`
	/// filtering is performed to see if the value is already a big number, and otherwise a new
	/// big number is created with the input's relevant transformation.
	@Override
	public void addFromJsonInstructions(MethodBuilder builder, int level, String source,
			Function<String, String> setter) {
		String coercer = "";
		Function<String, String> wrapper = Function.identity();
		
		if (this.isByte())
			coercer = ".byteValue()";
		else if (this.isShort())
			coercer = ".shortValue()";
		else if (this.isInt())
			coercer = ".intValue()";
		else if (this.isLong())
			coercer = ".longValue()";
		else if (this.isFloat())
			coercer = ".floatValue()";
		else if (this.isDouble())
			coercer = ".doubleValue()";
		
		if (this.type.getKind() == TypeKind.DECLARED) {
			if (this.isByte() || this.isShort() || this.isInt() || this.isLong()
			 || this.isFloat() || this.isDouble())
				wrapper = (s -> "new " + this.type.toString() + "(" + s + ")");
			else if (this.isBigInt())
				wrapper = (s -> s + " instanceof BigInteger ? (BigInteger) " + s + " : new BigInteger(" + s + ".integerValue())");
			else if (this.isBigInt())
				wrapper = (s -> s + " instanceof BigDecimal ? (BigDecimal) " + s + " : new BigDecimal(" + s + ".doubleValue())");
		}
	
		builder.addInstruction(level, 
				setter.apply(wrapper.apply(String.format("Json.valueAs(%s, %s.class).getValue()%s"
						, source, this.jsonType.getSimpleName(), coercer))) + ";");
	}
	
	/// {@inheritDoc}
	/// 
	/// The code directly uses [JsonFactory.makeValue][org.krab.json.JsonFactory#makeValue]; the field's type will
	/// make it so the adequate [JsonValue][org.krab.json.JsonValue] sub-type will be handled.
	/// 
	/// Primitive types are wrapped in their boxed counterpart.
	@Override
	public void addToJsonInstructions(MethodBuilder builder, int level, String factory, 
			String source, Function<String, String> setter) {
		Function<String,String> wrapper = Function.identity();
		
		// Primitive number types are wrapped in their boxed form to avoid type cast
		// conversions (e.g., call makeValue with an argument of type long while it
		// expects an int).
		if (this.type.getKind() == TypeKind.BYTE)
			wrapper = (s -> "Byte.valueOf(" + s + ")");
		if (this.type.getKind() == TypeKind.SHORT)
			wrapper = (s -> "Short.valueOf(" + s + ")");
		if (this.type.getKind() == TypeKind.INT)
			wrapper = (s -> "Integer.valueOf(" + s + ")");
		if (this.type.getKind() == TypeKind.LONG)
			wrapper = (s -> "Long.valueOf(" + s + ")");
		if (this.type.getKind() == TypeKind.FLOAT)
			wrapper = (s -> "Float.valueOf(" + s + ")");
		if (this.type.getKind() == TypeKind.DOUBLE)
			wrapper = (s -> "Double.valueOf(" + s + ")");
		
		builder.addInstruction(level, setter.apply(String.format(
				"%s.makeValue(%s)"
				, factory, wrapper.apply(source))) + ";");
	}
	
	/// Test if this instance represents the `byte` type or its boxed version
	/// 
	/// @return true iff the stored Java type is byte
	private boolean isByte() {
		return this.type.getKind() == TypeKind.BYTE || FieldType.typeEquals(env, type, Byte.class);
	}
	
	/// Test if this instance represents the `short` type or its boxed version
	/// 
	/// @return true iff the stored Java type is short
	private boolean isShort() {
		return this.type.getKind() == TypeKind.SHORT || FieldType.typeEquals(env, type, Short.class);
	}
	
	/// Test if this instance represents the `int` type or its boxed version
	/// 
	/// @return true iff the stored Java type is integer
	private boolean isInt() {
		return this.type.getKind() == TypeKind.INT || FieldType.typeEquals(env, type, Integer.class);
	}
	
	/// Test if this instance represents the `long` type or its boxed version
	/// 
	/// @return true iff the stored Java type is long
	private boolean isLong() {
		return this.type.getKind() == TypeKind.LONG || FieldType.typeEquals(env, type, Long.class);
	}
	
	/// Test if this instance represents the `float` type or its boxed version
	/// 
	/// @return true iff the stored Java type is float
	private boolean isFloat() {
		return this.type.getKind() == TypeKind.FLOAT || FieldType.typeEquals(env, type, Float.class);
	}
	
	/// Test if this instance represents the `double` type or its boxed version
	/// 
	/// @return true iff the stored Java type is double
	private boolean isDouble() {
		return this.type.getKind() == TypeKind.DOUBLE || FieldType.typeEquals(env, type, Double.class);
	}
	
	/// Test if this instance represents the [BigInteger][java.math.BigInteger] type
	/// 
	/// @return true iff the stored Java type is `BigInteger`
	private boolean isBigInt() {
		return FieldType.typeEquals(env, type, BigInteger.class);
	}
	
	/// Test if this instance represents the [BigDecimal][java.math.BigDecimal] type
	/// 
	/// @return true iff the stored Java type is `BigDecimal`
	private boolean isBigDecimal() {
		return FieldType.typeEquals(env, type, BigDecimal.class);
	}
	
	
	/// Attempt creating an instance of this type from the given Java type.
	/// Failure to do so results in an [Optional.empty][java.util.Optional#empty]
	/// being returned; success returns the instantiated `ScalarType` wrapped in
	/// an optional.
	/// 
	/// @param env the processing environment the field is being processed in
	/// @param type the type to make an instance out of
	/// @return the newly created instance if success
	public static Optional<? extends FieldType> tryMaking(ProcessingEnvironment env, TypeMirror type) {
		if (type.getKind() == TypeKind.DECLARED) {
			if (FieldType.typeEquals(env, type, Byte.class)
			 || FieldType.typeEquals(env, type, Short.class)
			 || FieldType.typeEquals(env, type, Integer.class)
			 || FieldType.typeEquals(env, type, Long.class)
			 || FieldType.typeEquals(env, type, Float.class)
			 || FieldType.typeEquals(env, type, Double.class)
			 || FieldType.typeEquals(env, type, BigInteger.class)
			 || FieldType.typeEquals(env, type, BigDecimal.class)
			 || FieldType.typeEquals(env, type, Number.class))
				return Optional.of(new ScalarType(env, type, JsonNumber.class));
			else if (FieldType.typeEquals(env, type, Boolean.class))
				return Optional.of(new ScalarType(env, type, JsonBoolean.class));
			else if (FieldType.typeEquals(env, type, String.class))
				return Optional.of(new ScalarType(env, type, JsonString.class));
		} else {
			if (type.getKind() == TypeKind.BYTE
			 || type.getKind() == TypeKind.SHORT
			 || type.getKind() == TypeKind.INT
			 || type.getKind() == TypeKind.LONG
			 || type.getKind() == TypeKind.FLOAT
			 || type.getKind() == TypeKind.DOUBLE)
				return Optional.of(new ScalarType(env, type, JsonNumber.class));
			else if (type.getKind() == TypeKind.BOOLEAN)
				return Optional.of(new ScalarType(env, type, JsonBoolean.class));
		}
		
		return Optional.empty();
	}
}

