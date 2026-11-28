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

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.PackageElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.processor.builder.FileBuilder;
import org.krab.json.annotation.processor.builder.MethodBuilder;

/// This class represents a field type that is a _collection_. Only two
/// types of collection is accepted by this annotation processor, namely
/// _lists_ and _sets_. This should cover most of users' usage of this
/// library, although more general collections could be added.
/// 
/// This type presents a nesting: we authorize any type that is a collection
/// of any type that is compatible with the annotation processor. This
/// allows nested types such as `List<Set<List<Integer>>>` and so on.
/// 
/// @author krab5
/// @version 1.0
public final class CollectionType extends ContainerType {
	/// Collection type. Supported collections are _lists_ and _sets_.
	public static enum Type {
		/// List collection type, i.e., anything implementing interface [java.util.List]
		LIST,
		/// Set collection type, i.e., anything implementing interface [java.util.Set]
		SET;
		
		/// Returns the type as Java code (i.e. something to be put in an instruction)
		/// 
		/// @return the Java bit associated to this
		public String asJavaCode() {
			return switch (this) {
				case LIST -> "List";
				case SET -> "Set";
			};
		}
		
		/// Provide a "default implementation" for this type, since the type handled is
		/// the interface in as most cases as possible. This is mandatory for instantiating
		/// the annotated type.
		/// 
		/// @return default implementation of this type as Java code
		public String defaultImplementation() {
			return switch (this) {
				case LIST -> "ArrayList";
				case SET -> "HashSet";
			};
		}
	}
	
	/// This collection's type.
	private final Type collectionType;
	
	/// Builds an instance from its outer type (collection type) and its inner type,
	/// i.e. the type in between &lt; and &gt;. This constructor cannot be called
	/// by the user, who should use [#tryMaking] instead.
	/// 
	/// @param env the processing environment in which the attribute is being processed
	/// @param type the full type represented by this field type
	/// @param collType collection type
	/// @param innerType type of the collection's elements
	private CollectionType(ProcessingEnvironment env, TypeMirror type, Type collType, FieldType innerType) {
		super(env, type, innerType);
		this.collectionType = collType;
	}
	
	/// Get this collection's type.
	/// 
	/// @return the collection's type (list or set)
	public Type getCollectionType() {
		return this.collectionType;
	}
	
	/// {@inheritDoc}
	/// 
	/// This adds the imports related to the collection ("outer") type,
	/// i.e. the interface ([java.util.List] or [java.util.Set]) and its associated default
	/// implementation.
	@Override
	public void addImports(FileBuilder builder, PackageElement currentPackage) {
		super.addImports(builder, currentPackage);
		
		builder.addImport("java.util." + this.collectionType.asJavaCode())
		       .addImport("java.util." + this.collectionType.defaultImplementation());
	}
	
	/// {@inheritDoc}
	/// 
	/// Like for [arrays][ArrayType], retrieving a value for this field
	/// from a JSON value consists in interpreting it as a [JSON array][org.krab.json.JsonArray],
	/// and iterating on it to add the values to the collection.
	@Override
	public void addFromJsonInstructions(MethodBuilder builder, int level, String source,
			Function<String,String> setter) {
		int uniqueId = builder.getInstructionNumber();
		builder.addInstruction(level, String.format(
				"JsonArray jsonArray%d = Json.valueAs(%s, JsonArray.class);"
				, uniqueId, source));
		builder.addInstruction(level, String.format(
				"%s list%d = new %s<>();"
				, this.asJavaCode()
				, uniqueId
				, this.collectionType.defaultImplementation()));
		
		builder.addInstruction(level, String.format(
				"for (JsonValue e%d : jsonArray%d) {"
				, level, uniqueId));
		
		this.getInnerType().addFromJsonInstructions(builder, level + 1, "e" + level,
				(String arg) -> String.format("list%d.add(%s)", uniqueId, arg));
		
		builder.addInstruction(level, "}");
		
		builder.addInstruction(level, setter.apply("list" + uniqueId) + ";").addNewline();
	}
	
	/// {@inheritDoc}
	/// 
	/// As for [arrays][ArrayType], exporting this field's value consists in
	/// creating a [JsonArray][org.krab.json.JsonArray] and populating it using its value.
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
	
	/// Try to create an instance of [CollectionType] using the given type.
	/// The method returns [Optional.empty][java.util.Optional#empty] if creating such 
	/// an instance is not possible, or an [Optional.of][java.util.Optional#of] of the
	/// result otherwise.
	/// 
	/// @param env the processing environment tied to the type being processed
	/// @param type the type to make the instance out of
	/// @param mode the enum mode (to be passed down the line)
	/// @return the created instance or `empty` if none could be made 
	public static Optional<? extends FieldType> tryMaking(ProcessingEnvironment env, TypeMirror type, 
			JsonField.EnumMode mode) {
		if (type.getKind() == TypeKind.DECLARED) {
			DeclaredType decType = (DeclaredType) type;
			
			if (FieldType.doesImplement(env, type, List.class)) {
				return FieldType.getFieldType(env, decType.getTypeArguments().getFirst(), mode)
					.map(ft -> new CollectionType(env, type, Type.LIST, ft));
			} else if (FieldType.doesImplement(env, type, Set.class)) {
				return FieldType.getFieldType(env, decType.getTypeArguments().getFirst(), mode)
					.map(ft -> new CollectionType(env, type, Type.SET, ft));
			}
		}
		
		return Optional.empty();
	}
}
