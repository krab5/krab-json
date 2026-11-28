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

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.PackageElement;
import javax.lang.model.type.TypeMirror;

import org.krab.json.annotation.processor.builder.FileBuilder;

/// Common super class for everything that looks like a "container" type,
/// i.e. a generic type. The type itself is the container and the instantiated
/// generic parameter is the "inner" type.
/// 
/// In practice, the only possible container types are arrays (as in, Java 
/// arrays), collections and options.
/// 
/// @author krab5
/// @version 1.0
public sealed abstract class ContainerType extends FieldType permits ArrayType, CollectionType, OptionalType {
	/// This type's inner type, i.e. the instantiated generic parameter,
	/// or the base type for arrays.
	private final FieldType innerType;
	
	/// Build a container type from its inner type. Subclasses must encode
	/// the container itself, one way or another.
	/// 
	/// @param env the environment the field is being processed in
	/// @param type the complete type being processed (collection type + type arguments)
	/// @param innerType that container's inner type
	protected ContainerType(ProcessingEnvironment env, TypeMirror type, FieldType innerType) {
		super(env, type);
		this.innerType = innerType;
	}
	
	/// Retrieve this container's inner type.
	/// 
	/// @return the inner type
	public FieldType getInnerType() {
		return this.innerType;
	}
	
	/// {@inheritDoc}
	/// 
	/// The imports related to this container's inner type are added;
	/// while the imports for the container itself is left to the subclasses'
	/// implementation.
	@Override
	public void addImports(FileBuilder builder, PackageElement currentPackage) {
		this.getInnerType().addImports(builder, currentPackage);
	}
}
