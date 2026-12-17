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
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;

import org.krab.json.Jsonifiable;
import org.krab.json.annotation.processor.builder.FileBuilder;
import org.krab.json.annotation.processor.builder.MethodBuilder;

/// Represents any type that is "jsonifiable", i.e.:
///   1. Implementing the [Jsonifiable][org.krab.json.Jsonifiable] interface
///   2. Definition a static, public `fromJson` method taking a [JsonValue][org.krab.json.JsonValue]
///      as input and return an instance of this type
/// 
/// @author krab5
/// @version 1.0
public final class JsonifiableType extends FieldType {
	/// Construct an instance based on the (presumably) jsonifiable
	/// type.
	/// 
	/// @param env processing environment for the field
	/// @param type Java type of the field
	public JsonifiableType(ProcessingEnvironment env, TypeMirror type) {
		super(env, type);
	}

	/// {@inheritDoc}
	/// 
	/// Add an import for this type if it is not in the same package
	/// as the source.
	@Override
	public void addImports(FileBuilder builder, PackageElement currentPackage) {
		if (!FieldType.getPackage(((DeclaredType) this.type).asElement()).equals(currentPackage)) {
			builder.addImport(((TypeElement) ((DeclaredType) this.type).asElement()).getQualifiedName().toString());
		}
	}
	
	/// {@inheritDoc}
	/// 
	/// This method leverages the fact that this type defines
	/// a `fromJson` method, as required.
	@Override
	public void addFromJsonInstructions(MethodBuilder builder, int level, String source, 
			Function<String, String> setter) {
		builder.addInstruction(level,
				setter.apply(String.format("%s.fromJson(Json.valueAs(%s, JsonObject.class))", 
						((DeclaredType) this.type).asElement().getSimpleName(), source)) + ";");
		//               ^^^^^^^^^^^^^ the type *must* be a declared type because to be a
		//                             jsonifiable one must implement the related interface
		//                             This is supposedly ensured by the annotation processor 
	}
	
	/// {@inheritDoc}
	/// 
	/// This method leverages the fact that this type implements
	/// [Jsonifiable][org.krab.json.Jsonifiable] and thus defines a `toJson` method.
	@Override
	public void addToJsonInstructions(MethodBuilder builder, int level, String factory, String source,
			Function<String,String> setter) {
		builder.addInstruction(level,
				setter.apply(String.format("%s.toJson(%s)", source, factory)) + ";");
	}
	
	/// Attempt creating an instance of this class from the given Java type.
	/// Upon success, the new instance is returned (wrap in an optional); otherwise,
	/// [Optional.empty][java.util.Optional#empty()] is returned.
	/// 
	/// @param env processing environment in which the field is being processed
	/// @param type type to make an instance out of
	/// @return the resulting field type instance, if the processing was successful (or 
	///         [Optional.empty][java.util.Optional#empty] otherwise)
	public static Optional<? extends FieldType> tryMaking(ProcessingEnvironment env, TypeMirror type) {
		if (FieldType.doesImplement(env, type, Jsonifiable.class)) {
			return Optional.of(new JsonifiableType(env, type));
		}
		
		return Optional.empty();
	}
}
