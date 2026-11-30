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

import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.krab.json.annotation.JsonField;
import org.krab.json.annotation.processor.builder.FileBuilder;
import org.krab.json.annotation.processor.builder.MethodBuilder;

/// This interface abstracts the internal representation for a field type,
/// both as a Java type and as a JSON value type, facilitating the conversion
/// of fields back and forth with JSON values.
/// 
/// This interface is sealed because the possible types are fixed and should
/// not be extended by the user.
/// 
/// @author krab5
/// @version 1.0
public sealed abstract class FieldType permits ScalarType, JsonifiableType, ContainerType, EnumType {
	/// Processing environment in which the source field (and thus its type) is
	/// being processed in
	protected final ProcessingEnvironment env;
	
	/// The Java type associated with this field type
	protected final TypeMirror type;
	
	/// Create a field type by filling in its main attributes.
	/// 
	/// @param env the processing environment
	/// @param type the Java type
	protected FieldType(ProcessingEnvironment env, TypeMirror type) {
		this.env = env;
		this.type = type;
	}
	
	/// Get this field type's associated Java type.
	/// 
	/// @return the Java type
	public TypeMirror getType() {
		return this.type;
	}
	
	/// Get this type as a Java type, to be used when generating code.
	/// 
	/// @return string representing the Java code for this type
	public String asJavaCode() {
		return this.type.toString();
	}
	
	/// Add any imports related to this type, so that the generated code
	/// can reference its components. The package of the generated class
	/// is provided to avoid imports pointing to types in the same package.
	/// 
	/// @param builder the file to add the imports to
	/// @param currentPackage package in which the file is added
	public abstract void addImports(FileBuilder builder, PackageElement currentPackage);
	
	/// Add the piece of code necessary to retrieve the field from the source
	/// [JSON value][org.krab.json.JsonValue] to the member `fromJson` method of the builder,
	/// using the provided setter. 
	/// For prettyness purposes, the code should be indented by the given 
	/// indent level.
	/// 
	/// @param builder current method to add instructions to
	/// @param level indent level for the instructions
	/// @param source value to be retrieved from
	/// @param setter string transformer representing the setter function/
	///               instruction to use after having retrieved the content
	///               of the JSON value
	public abstract void addFromJsonInstructions(MethodBuilder builder, int level,
			String source, Function<String,String> setter);
	
	/// Add the piece of code necessary to export this field from the given
	/// source to a [JSON value][org.krab.json.JsonValue] to the static `toJson` method of
	/// the builder. The output value is altered using the provided setter
	/// instruction. For prettyness reason, the given indent level should be 
	/// used by the added instructions.
	/// 
	/// To create new JSON value, the code may use the provided factory variable,
	/// which is guaranteed to be a [JsonFactory][org.krab.json.JsonFactory] instance.
	/// 
	/// @param builder current method to add the instructions to
	/// @param level indent level to use for the instructions
	/// @param factory variable name corresponding to a [JsonFactory][org.krab.json.JsonFactory] for creating
	///                JSON values
	/// @param source source to be transformed to JSON
	/// @param setter the function/instruction to be used to effectively complete
	///               the to-JSON transformation
	public abstract void addToJsonInstructions(MethodBuilder builder, int level, String factory, 
			String source, Function<String, String> setter);
	
	
	/// Try to "guess" the field type associated with the given Java type.
	/// This method returns an [empty optional][java.util.Optional#empty] is no adequate
	/// field type could be constructed, or the field type instance if it could
	/// be done successfully.
	/// 
	/// The implementation consists in trying the `tryMaking` method of each
	/// of the permitted `FieldType` subclasses and or-ing them. In the (probably
	/// unlikely) eventuality where a new field type must be added, this method
	/// must be altered to "register" the new type.
	/// 
	/// To avoid such a coupling, reflection could be used, but that would be a 
	/// bit of a waste of time (literally) since the class is sealed.
	/// 
	/// @param env the environment in which the type is being processed
	/// @param type the Java type to be processed
	/// @param mode the enum mode to use in case an enumeration is encountered
	///             down the line
	/// @return the field type obtained by inspecting the input type, or [Optional.empty][java.util.Optional#empty]
	///         if no type could be created
	public static Optional<FieldType> getFieldType(ProcessingEnvironment env, TypeMirror type, JsonField.EnumMode mode) {
		return Optional.<FieldType>empty()
				.or(() -> ArrayType.tryMaking(env, type, mode))
				.or(() -> CollectionType.tryMaking(env, type, mode))
				.or(() -> EnumType.tryMaking(env, type, mode))
				.or(() -> JsonifiableType.tryMaking(env, type))
				.or(() -> OptionalType.tryMaking(env, type, mode))
				.or(() -> ScalarType.tryMaking(env, type));
	}
	
	/// Utility function retrieving the package of a given element,
	/// even if the element is nested.
	/// 
	/// @param element the element to get the package of
	/// @return the element's package
	public static PackageElement getPackage(Element element) {
		if (element.getKind() == ElementKind.PACKAGE)
			return (PackageElement) element;
		return getPackage(element.getEnclosingElement());
	}
	
	/// Utility function that calculates every interfaces implemented by
	/// the input, directly or indirectly.
	/// 
	/// @param typeElt type from which to retrieve the implemented (or 
	///                extended) interfaces
	/// @return set of interfaces directly or indirectly implemented by the
	///         input
	public static Set<TypeElement> calculateAllInterfaces(TypeElement typeElt) {
		Set<TypeElement> interfaces = new HashSet<>();
		
		Deque<TypeElement> toBeTreated = new LinkedList<>();
		toBeTreated.push(typeElt);
		
		while (!toBeTreated.isEmpty()) {
			TypeElement current = toBeTreated.pop();
			
			if (current.getKind() == ElementKind.INTERFACE)
				interfaces.add(current);
			
			for (TypeMirror m : current.getInterfaces()) {
				if (m.getKind() == TypeKind.DECLARED)
					toBeTreated.push((TypeElement) ((DeclaredType) m).asElement());
			}
			
			if (current.getSuperclass().getKind() == TypeKind.DECLARED) {
				toBeTreated.push((TypeElement) ((DeclaredType) current.getSuperclass()).asElement());
			}
		}
		
		return interfaces;
	}
	
	/// Utility function that tests if the given type implements
	/// the given interface, provided as a [Class][java.lang.Class] object,
	/// directly or indirectly.
	/// 
	/// @param env processing environment (to retrieve the type's interfaces and
	///            the interface's `TypeElement` equivalent)
	/// @param type type to check
	/// @param intf interface to check against, as a `Class` object
	/// @return true iff this type is a declared type implementing `intf` directly
	///              or indirectly
	public static boolean doesImplement(ProcessingEnvironment env, TypeMirror type, Class<?> intf) {
		if (type.getKind() == TypeKind.DECLARED) {
			TypeElement typeElt = (TypeElement) ((DeclaredType) type).asElement();
			TypeElement intfElt = env.getElementUtils().getTypeElement(intf.getCanonicalName());
			Set<TypeElement> intfs = calculateAllInterfaces(typeElt);
			return intfs.stream().anyMatch(x -> x.equals(intfElt));
		}
		
		return false;
	}
	
	/// Utility function for testing that two types are equals, one of which being
	/// provided as a [TypeMirror][javax.lang.model.type.TypeMirror] instance (typically
	/// coming from the annotation processor) and the other as a [Class][java.lang.Class]
	/// object.
	/// 
	/// Equality is checked using [Object#equals] on the type elements associated with
	/// both parameters.
	/// 
	/// @param env processing environment (used to retrieve the type element associated with `klass`)
	/// @param type type to check
	/// @param klass class to check against
	/// @return true iff `type` and `klass` are the same declared type as per the JavaX model API
	public static boolean typeEquals(ProcessingEnvironment env, TypeMirror type, Class<?> klass) {
		if (type.getKind() == TypeKind.DECLARED) {
			TypeElement typeElt = (TypeElement) ((DeclaredType) type).asElement();
			TypeElement klassElt = env.getElementUtils().getTypeElement(klass.getCanonicalName());
			return typeElt.equals(klassElt);
		}
		
		return false;
	}
}
