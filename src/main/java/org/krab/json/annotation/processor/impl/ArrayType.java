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

import java.util.Optional;
import java.util.function.Function;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.processor.builder.MethodBuilder;

/// This class represents an array type field, i.e. any field with type
/// `T[]` with `T` being itself any type (including an array type).
/// 
/// This is a specialization of a [ContainerType].
/// 
/// @author krab5
/// @version 1.0
public final class ArrayType extends ContainerType {
	/// Construct an instance from the "inner" (or _base_) type of the
	/// array. This constructor cannot be called by the user, who should
	/// use [#tryMaking] instead.
	/// 
	/// @param env processing environment for the type
	/// @param type the actual type associated with this field type
	/// @param innerType this array's inner/base type as a field type
	private ArrayType(ProcessingEnvironment env, TypeMirror type, FieldType innerType) {
		super(env, type, innerType);
	}
	
	/// {@inheritDoc}
	/// 
	/// As for [collections][CollectionType], retrieving an instance
	/// from a JSON value means treating this value as an array and
	/// iterating over it ([JsonArray][org.krab.json.JsonArray]s are [Iterable]), then let the
	/// inner type handle retrieving the values.
	@Override
	public void addFromJsonInstructions(MethodBuilder builder, int level, String source,
			Function<String,String> setter) {
		int uniqueId = builder.getInstructionNumber();
		builder.addInstruction(level, String.format(
				"JsonArray jsonArray%d = Json.valueAs(%s, JsonArray.class);"
				, uniqueId, source))
		       .addInstruction(level, String.format(
				"%1$s[] array%2$d = new %1$s[jsonArray%2$d.getSize()];"
				, this.getInnerType().asJavaCode(), uniqueId))
		       .addInstruction(level, String.format(
				"for (int i%d = 0; i < array%d.length; i++) {"
				, level, uniqueId));
	
		// Delegate handling the values to the inner type directly
		this.getInnerType().addFromJsonInstructions(builder, level + 1, 
				String.format("jsonArray%d.get(i%d)", uniqueId, level),
				(String arg) -> String.format("array%d[i%d] = %s", uniqueId, level, arg));
		
		builder.addInstruction(level, "}")
		       .addInstruction(level, setter.apply("array" + uniqueId) + ";")
		       .addNewline();
	}
	
	/// {@inheritDoc}
	/// 
	/// As for [collections][CollectionType], this field is turned into
	/// a JSON array, populated by iterating on its value, letting the inner
	/// type handle the specifics of exporting its values.
	@Override
	public void addToJsonInstructions(MethodBuilder builder, int level, String factory,
			String source, Function<String,String> setter) {
		int uniqueId = builder.getInstructionNumber();
		builder.addInstruction(level, String.format(
				"JsonArray array%d = %s.createArray();"
				, uniqueId, factory));
		builder.addInstruction(level, String.format(
				"for (%s e%d : %s) {"
				, this.getInnerType().asJavaCode(), level, source));
		
		this.getInnerType().addToJsonInstructions(builder, level + 1, factory, "e" + level,
				(String arg) -> String.format("array%d.add(%s)", uniqueId, arg));
		
		builder.addInstruction(level, "}")
		       .addInstruction(level, setter.apply("array" + uniqueId) + ";")
		       .addNewline();
	}
	
	/// Attempt to make an `ArrayType` out of the given type. If this works, returns
	/// the result wrapped in an option; otherwise, return the empty optional.
	/// 
	/// A type can be turned into an array if its kind is `ARRAY` (simple enough).
	/// 
	/// @param env processing environment of the type
	/// @param type the type to process
	/// @param mode enumeration mode to be used possibly down the line with the inner
	///             type
	/// @return the array type if it is adequate for the given type
	public static Optional<? extends FieldType> tryMaking(ProcessingEnvironment env, TypeMirror type,
			JsonField.EnumMode mode) {
		if (type.getKind() == TypeKind.ARRAY) {
			return FieldType.getFieldType(env, ((javax.lang.model.type.ArrayType) type).getComponentType(), mode)
				.map(ft -> new ArrayType(env, type, ft));
		} else {
			return Optional.empty();
		}
	}
}
