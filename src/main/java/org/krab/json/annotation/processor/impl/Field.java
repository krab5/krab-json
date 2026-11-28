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

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.PackageElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;

import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.processor.builder.AttributeBuilder;
import org.krab.json.annotation.processor.builder.FileBuilder;
import org.krab.json.annotation.processor.builder.MethodBuilder;
import org.krab.json.annotation.processor.builder.Reach;
import org.krab.json.annotation.processor.builder.TypeBuilder;
import org.krab.json.annotation.processor.exception.JsonAnnotationException;
import org.krab.json.annotation.processor.exception.UnsupportedTypeException;

/// This class serves as internal representation for a record _field_,
/// gathering Java- and JSON-related informations altogether. These
/// informations are used for creating the builder, and especially its
/// `build`, `fromJson` and `toJson` methods.
/// 
/// A field with a compatible type is associated with a "JSON type"
/// under the form of a [FieldType] instance, that determines how the
/// field is exported to and imported from a JSON value. The way the
/// field type is determined is as such:
///  - primitive types + their boxed equivalents and their big number 
///    equivalent, as well as the `String` type are turned into a
///    [ScalarType] instance
///  - enums are turned into an [EnumType]
///  - arrays of elements of type `T` are turned into an [ArrayType] with 
///    an "inner" type equal to the [FieldType] associated with `T`
///  - collections (lists and sets only) of elements of type `T` are
///    are turned into a [CollectionType] with an "inner" type equal
///    to the [FieldType] associated with `T`
///  - optionals of an element of type `T` are turned into an [OptionalType]
///    with an "inner" type equal to the [FieldType] associated with `T`
///  - any [Jsonifiable][org.krab.json.Jsonifiable] type is turned into a [JsonifiableType] instance
/// 
/// @author krab5
/// @version 1.0
public class Field {
	/// Type representation used to derive JSON transformations
	private final FieldType jsonType;
	
	/// Key associated with the field when outputting the enclosing
	/// record as a JSON object
	private final String jsonName;
	
	/// The field's actual Java type
	private final TypeMirror javaType;
	
	/// The field's name
	private final String javaName;
	
	/// The field's associated getter (this is for safety, as fields `field`
	/// in a record are associated with getter `field()`)
	private final String getter;
	
	
	/// Construct an instance based on this class's field. This constructor
	/// is not to be called by the user, which must rely on the static
	/// factory method [#createField].
	/// 
	/// @param jsonType this field's JSON type, presumably derived from `javaType`
	/// @param jsonName this field's associated key in a JSON object
	/// @param javaType this field's actual Java type
	/// @param javaName this field's name
	/// @param getter this field's associated getter function
	private Field(FieldType jsonType, String jsonName, TypeMirror javaType, String javaName, String getter) {
		this.jsonType = jsonType;
		this.jsonName = jsonName;
		this.javaType = javaType;
		this.javaName = javaName;
		this.getter = getter;
	}
	
	/// Retrieve this field's JSON type.
	/// 
	/// @return the JSON type
	public FieldType getJsonType() {
		return this.jsonType;
	}
	
	/// Retrieve this field's JSON name (key in the class's associated
	/// JSON objects).
	/// 
	/// @return the JSON name
	public String getJsonName() {
		return this.jsonName;
	}
	
	/// Retrieve this field's Java type, as found in the record's 
	/// definition.
	/// 
	/// @return the Java type
	public TypeMirror getJavaType() {
		return this.javaType;
	}
	
	/// Retrieve this field's Java name, as found in the record's
	/// definition.
	/// 
	/// @return the Java name
	public String getJavaName() {
		return this.javaName;
	}
	
	/// Retrieve this field's getter, presumably automatically associated
	/// with the attribute by Java.
	/// 
	/// @return the getter
	public String getGetter() {
		return this.getter;
	}
	
	
	/// Turn this field into an attribute as it would be found in
	/// a class. This is used when generating the builder class, to
	/// declare the various elements to be used when building the record's
	/// instance.
	/// 
	/// By default, fields are `null` (no assignment), except collections
	/// which are initialized using their default implementation, and optionals
	/// which are assigned to [java.util.Optional#empty()].
	/// 
	/// @return attribute represented by this class, as an [AttributeBuilder]
	public AttributeBuilder asAttribute() {
		AttributeBuilder builder = new AttributeBuilder()
			.addJavadoc(String.format("<p>Builder's version of field %s</p>", this.javaName))
			.setName(this.javaName)
			.setReach(Reach.PRIVATE)
			.setType(this.javaType.toString());
		
		if (this.jsonType instanceof CollectionType ct)
			builder.setValue("new " + ct.getCollectionType().defaultImplementation() + "<>()");
		
		if (this.jsonType instanceof OptionalType)
			builder.setValue("Optional.empty()");
		
		return builder;
	}
	
	/// Add to the file the imports required by this field to avoid 
	/// unbound references.
	/// 
	/// @param builder the file being written (containing the builder)
	/// @param currentPackage used to determine useless imports to classes
	///                       enclosed in the package
	public void addRelevantImports(FileBuilder builder, PackageElement currentPackage) {
		this.jsonType.addImports(builder, currentPackage);
	}
	
	/// Add the setter methods related to this field in the given builder.
	/// 
	/// A field `name` of type `T` is associated with a `setName(T value)` setter
	/// method that returns the builder (to be able to chain setters). If `T` is
	/// a collection type `Collection<S>`, this method also adds a `addName(S value)`
	/// method (still return the builder) for convenience. Last, if `T` is an
	/// optional `Optional<S>`, then the methods adds a second setter 
	/// `setName(S value)` that will populate the field using [java.util.Optional#of].
	/// 
	/// @param builder the type representing the builder being generated
	/// @param className the builder's name, used as return type for all
	///                  the generated methods
	public void addSetterMethods(TypeBuilder builder, String className) {
		
		if (this.jsonType instanceof CollectionType) {
			String adderName = "add" + this.javaName.substring(0, 1).toUpperCase()
					+ this.javaName.substring(1);
			
			TypeMirror innerType = ((DeclaredType) this.javaType).getTypeArguments().getFirst();
			
			MethodBuilder addMethodBuilder = new MethodBuilder()
					.setSignature(sigBuilder -> sigBuilder
							.addJavadoc(String.format("""
									<p>Adds an element to %s</p>
									@param e value to add
									@return this builder
									""", this.javaName))
							.setReach(Reach.PUBLIC)
							.setType(className)
							.setName(adderName)
							.addParameter(innerType.toString(), "e"))
					.addInstruction(String.format(
							"this.%s.add(e);"
							, this.javaName))
					.addInstruction("return this;");
			builder.addMethod(addMethodBuilder);
		}
		
		String setterName = "set" + this.javaName.substring(0, 1).toUpperCase()
				+ this.javaName.substring(1);
		
		if (this.jsonType instanceof OptionalType) {
			TypeMirror innerType = ((DeclaredType) this.javaType).getTypeArguments().getFirst();
			
			MethodBuilder setOptionMethodBuilder = new MethodBuilder()
					.setSignature(sigBuilder -> sigBuilder
							.addJavadoc(String.format("""
									<p>Sets an optional attribute with an element, making it non-empty</p>
									@param e value to set the field to
									@return this builder
									""", this.javaName))
							.setReach(Reach.PUBLIC)
							.setType(className)
							.setName(setterName)
							.addParameter(innerType.toString(), "e"))
					.addInstruction(String.format(
							"this.%s = Optional.of(e);"
							, this.javaName))
					.addInstruction("return this;");
			builder.addMethod(setOptionMethodBuilder);
		}
		
		MethodBuilder setMethodBuilder = new MethodBuilder()
				.setSignature(sigBuilder -> sigBuilder
						.addJavadoc(String.format("""
								<p>Sets the value of %s</p>
								@param e value to set the attribute to
								@return this builder
								""", this.javaName))
						.setReach(Reach.PUBLIC)
						.setType(className)
						.setName(setterName)
						.addParameter(this.javaType.toString(), "e"))
				.addInstruction(String.format(
						"this.%s = e;"
						, this.javaName))
				.addInstruction("return this;");
		builder.addMethod(setMethodBuilder);
	}
	
	/// Add the instructions required to set this field from a given [JsonValue][org.krab.json.JsonValue],
	/// appended to the builder's `fromJson(JsonValue)` member method. The
	/// instructions use the predefined setters from the builder, and the value
	/// extracted is done so using the field's JSON name (key in the object).
	/// 
	/// @param builder the `fromJson` method as a
	///        [MethodBuilder][org.krab.json.annotation.processor.builder.MethodBuilder]
	/// @param argument name of the function's argument (the one holding the value)
	public void addFromJsonInstructions(MethodBuilder builder, String argument) {
		String setterName = "set" + this.javaName.substring(0, 1).toUpperCase()
				+ this.javaName.substring(1);
		
		this.jsonType.addFromJsonInstructions(builder, 0,
				String.format("%s.get(\"%s\")", argument, this.jsonName),
				(String arg) -> String.format("this.%s(%s)", setterName, arg));
	}
	
	/// Add the instructions required to export this field to a JSON value,
	/// appended to the builder's `toJson` static method, which input is an
	/// instance of the annotated record. The record value is associated
	/// with the key defined by this field.
	/// 
	/// @param builder the `toJson` method as a 
	///        [MethodBuilder][org.krab.json.annotation.processor.builder.MethodBuilder]
	/// @param factory name of the factory variable to use (a [JsonFactory][org.krab.json.JsonFactory], presumably)
	/// @param argument name of the method's input
	/// @param target name of the object being built
	public void addToJsonInstructions(MethodBuilder builder, String factory, String argument, String target) {
		String getterName = this.javaName; // Because it is a record
		
		this.jsonType.addToJsonInstructions(builder, 0,
				factory,
				String.format("%s.%s()", argument, getterName),
				(String arg) -> String.format("%s.add(\"%s\", %s)", target, this.jsonName, arg));
	}
	
	/// Create an instance based on the information retrieved from the annotated
	/// record field. The field's JSON type is "guessed" based on the Java type,
	/// if possible (otherwise, an exception is thrown).
	/// 
	/// All the information should be retrievable from the annotated element.
	/// 
	/// @param env the processing environment, used in particular to get utilities
	/// @param annot the annotation attached to the element
	/// @param javaType the annotated field's Java type
	/// @param javaName the annotated field's Java name
	/// @param getter the annotated field's associated getter method
	/// @return the new instance of `Field`
	/// @throws JsonAnnotationException thrown if the method cannot "guess" the
	///         required information (typically, because a type is not supported)
	public static Field createField(ProcessingEnvironment env, 
			JsonField annot, TypeMirror javaType, String javaName, String getter) throws JsonAnnotationException {
		Optional<FieldType> fieldType = FieldType.getFieldType(env, javaType, annot.mode());
		
		if (fieldType.isPresent())
			return new Field(fieldType.get(), annot.value(), javaType, javaName,
					getter.isBlank() ? javaName : getter);
		
		throw new UnsupportedTypeException("type " + javaType.toString() + " is not supported");
	}
	
}
