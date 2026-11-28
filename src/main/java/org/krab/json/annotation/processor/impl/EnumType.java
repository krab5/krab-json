/* krab-json - Krab's lightweight JSON value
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
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.JsonField.EnumMode;
import org.krab.json.annotation.processor.builder.FileBuilder;
import org.krab.json.annotation.processor.builder.MethodBuilder;

/// Class representing field types that are _enumerations_ (i.e., declared
/// using the `enum` Java keyword). Enumerations may be linked to JSON
/// values in two ways: either using their _ordinal_ (their order in the
/// declaration, as returned by [Enum#ordinal()]) or using their _name_
/// (token used to declare each literal, as returned by [Enum#name()]).
/// 
/// @author krab5
/// @version 1.0
public final class EnumType extends FieldType {
	/// Actual enumeration type for the field
	private final TypeElement enumType;
	
	/// Interpretation mode for this enum (by name or by "value"/ordinal)
	private final JsonField.EnumMode enumMode;
	
	/// Construct an enumeration type from its type element and interpretation
	/// mode. This constructor cannot be called by the user, who should use
	/// [#tryMaking] instead.
	///
	/// @param env the environment the field is being processed in
	/// @param type the type being processed, assumed to be an enum type 
	/// @param enumMode interpretation mode (ordinal/name) for handling 
	///                 the enum's literals
	private EnumType(ProcessingEnvironment env, TypeMirror type, JsonField.EnumMode enumMode) {
		super(env, type);
		this.enumType = (TypeElement) ((DeclaredType) type).asElement();
		this.enumMode = enumMode;
	}

	/// {@inheritDoc}
	@Override
	public void addImports(FileBuilder builder, PackageElement currentPackage) {
		if (!FieldType.getPackage(this.enumType).equals(currentPackage))
			builder.addImport(this.enumType.getQualifiedName().toString());
	}

	/// {@inheritDoc}
	/// 
	/// How the field is assigned depends on the enum mode. In
	/// [JsonField.EnumMode.BY_VALUE][org.krab.json.annotation.JsonField.EnumMode#BY_VALUE]
	/// mode, the source is turned into a [JsonNumber][org.krab.json.JsonNumber] and mapped to an enum
	/// literal. In [JsonField.EnumMode.BY_NAME][org.krab.json.annotation.JsonField.EnumMode#BY_NAME],
	/// the source is turned into a [JsonString][org.krab.json.JsonString]
	/// and parsed using [Enum#valueOf]. Failure to map a value to a literal results in
	/// a [JsonSchemaException][org.krab.json.exception.JsonSchemaException] being thrown. 
	@Override
	public void addFromJsonInstructions(MethodBuilder builder, int level, String source,
			Function<String, String> setter) {
		int uniqueId = builder.getInstructionNumber();
		
		if (this.enumMode == EnumMode.BY_NAME) {
			builder.addInstruction(level, String.format(
					"String arg%d = Json.valueAs(%s, JsonString.class).getValue();"
					, uniqueId, source));
			builder.addInstruction("try {");
			builder.addInstruction(level + 1, setter.apply(String.format(
					"%s.valueOf(arg%d)"
					, this.enumType.getQualifiedName(), uniqueId)) + ";");
			builder.addInstruction(level, "} catch (IllegalArgumentException e) {");
			builder.addInstruction(level + 1, String.format("""
					throw new JsonSchemaException(String.format("unexpected string '%%s' in JSON value"
							+ "(incompatible with associated enum type %s)", arg%d), e);
					""", this.enumType.getQualifiedName(), uniqueId));
			builder.addInstruction(level, "}");
		} else {
			builder.addInstruction(level, String.format(
					"int arg%d = Json.valueAs(%s, JsonNumber.class).getValue().intValue();"
					, uniqueId, source));
			builder.addInstruction(level, String.format(
					"if (arg%1$d >= 0 && arg%1$d <= %2$s.values().length)"
					, uniqueId, this.enumType.getQualifiedName()));
			builder.addInstruction(level + 1, setter.apply(String.format(
					"%s.values()[arg%d]"
					, this.enumType.getQualifiedName(), uniqueId)) + ";");
			builder.addInstruction(level, "else");
			builder.addInstruction(level + 1, String.format("""
					throw new JsonSchemaException(String.format("unexpected integer value %%d for enum type %s "
							+ "(enum type contains %%d values)", arg%d, %s.values().length));
					""", this.enumType.getQualifiedName(), uniqueId, this.enumType.getQualifiedName()));
		}
	}

	/// {@inheritDoc}
	/// 
	/// The way the JSON value is built depends on the mode.
	@Override
	public void addToJsonInstructions(MethodBuilder builder, int level, String factory, String source,
			Function<String, String> setter) {
		builder.addInstruction(level, setter.apply(String.format(
				"%s.makeValue(%s.%s())"
				, factory, source, this.enumMode == EnumMode.BY_NAME ? "name" : "ordinal")) + ";");
	}

	
	/// Attempt to create an instance of this class from the given type and mode.
	/// Failure to make the enum type leads to an [Optional.empty()][java.util.Optional#empty()]
	/// being returned, while success results in an [Optional.of()][java.util.Optional#of()] of
	/// the created instance.
	/// 
	/// @param env the processing environment the field is being processed in
	/// @param type the type to process
	/// @param mode the enum mode to use (by name or by value)
	/// @return the optional containing the created instance, if successful
	public static Optional<? extends FieldType> tryMaking(ProcessingEnvironment env, TypeMirror type, EnumMode mode) {
		if (type.getKind() == TypeKind.DECLARED) {
			TypeElement typeElt = (TypeElement) ((DeclaredType) type).asElement();
			if (typeElt.getKind() == ElementKind.ENUM) {
				return Optional.of(new EnumType(env, type, mode));
			}
		}
		
		return Optional.empty();
	}
}
