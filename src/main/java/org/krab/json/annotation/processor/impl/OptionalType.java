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
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.processor.builder.FileBuilder;
import org.krab.json.annotation.processor.builder.MethodBuilder;

/// Represents the [Optional][java.util.Optional] of a type. This particular field type
/// makes it a bit "cleaner" (and safer) to work with undefined values,
/// compared to using `null`. When importing from a JSON object, if the
/// field's key is not present, the field may be set to [java.util.Optional#empty()]
/// rather than throwing an exception or worse, leaving the field `null`.
/// 
/// @author krab5
/// @version 1.0
public final class OptionalType extends ContainerType {
	/// Create an instance based on the optional's inner type;
	/// 
	/// @param type type inside the optional
	public OptionalType(ProcessingEnvironment env, TypeMirror type, FieldType fieldType) {
		super(env, type, fieldType);
	}
	
	/// {@inheritDoc}
	/*@Override
	public String asJavaCode() {
		if (this.getInnerType() instanceof ScalarType)
			return "Optional<" + ((ScalarType) this.getInnerType()).boxedType() + ">";
		else
			return "Optional<" + this.getInnerType().asJavaCode() + ">";
	}*/

	/// {@inheritDoc}
	/// 
	/// Adds `java.util.Optional`, as expected.
	@Override
	public void addImports(FileBuilder builder, PackageElement currentPackage) {
		super.addImports(builder, currentPackage);
		builder.addImport("java.util.Optional");
	}

	/// {@inheritDoc}
	/// 
	/// In the main library, the absence of value is treated rather "gracefully",
	/// using the special [JsonNull][org.krab.json.JsonNull] class. Instances of that class are turned
	/// into [Optional.empty][java.util.Optional#empty] and others to [Optional.of][java.util.Optional#of] using the inner type's
	/// own `fromJson` instructions.
	@Override
	public void addFromJsonInstructions(MethodBuilder builder, int level, String source, 
			Function<String,String> setter) {
		builder.addInstruction(level, String.format("if (!(%s instanceof JsonNull)) {", source));
		
		this.getInnerType().addFromJsonInstructions(builder, level + 1, source,
				(String s) -> setter.apply("Optional.of(" + s + ")"));
		
		builder.addInstruction(level, "}");
	}
	
	/// {@inheritDoc}
	/// 
	/// The value of the inner type is "recorded" in the JSON value only
	/// if it is present.
	public void addToJsonInstructions(MethodBuilder builder, int level, String factory, String source,
			Function<String, String> setter) {
		builder.addInstruction(level, String.format("if (%s.isPresent()) {", source));
		
		this.getInnerType().addToJsonInstructions(builder, level + 1, factory, source + ".get()", setter);
		
		builder.addInstruction(level, "}");
	}
	
	
	public static Optional<? extends FieldType> tryMaking(ProcessingEnvironment env, TypeMirror type, JsonField.EnumMode mode) {
		if (type.getKind() == TypeKind.DECLARED) {
			DeclaredType decType = (DeclaredType) type;
			
			if (FieldType.typeEquals(env, type, Optional.class))
				return FieldType.getFieldType(env, decType.getTypeArguments().getFirst(), mode)
					.map(ft -> new OptionalType(env, type, ft));
		}
		
		return Optional.empty();
	}
}
