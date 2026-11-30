/* krab-json - Krab's lightweight JSON library
 * Copyright (C) 2026  Krab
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
package org.krab.json.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/// This annotation is to be used on a general class to indicate that it
/// can be safely transformed from and to a JSON object. For record, it is
/// better to us [JsonRecord].
/// 
/// No automation is provided for this annotation, except basic static checking
/// that the class is compatible with the architecture, i.e. that:
///  1. it implements the [Jsonifiable][org.krab.json.Jsonifiable] interface (and thus 
///     implements [Jsonifiable.toJson()][org.krab.json.Jsonifiable#toJson()]
///  2. it provides a public, static `fromJson` method that takes as input a 
///     [JsonValue][org.krab.json.JsonValue] and outputs an instance of the class
/// 
/// @author krab
/// @version 1.0
@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface JsonClass {

}
