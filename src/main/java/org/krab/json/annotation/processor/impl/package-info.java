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

/// This package contains classes and interfaces related to the implementation
/// of [JsonAnnotationProcessor][org.krab.json.annotation.processor.JsonAnnotationProcessor].
/// This is mostly stuff to capture the relevant
/// information from a record's fields and "understand" their type through
/// the lens of JSON. All of this should NOT be used by the user directly,
/// and only makes sense in the context of annotation processing.
/// 
/// @see org.krab.json.annotation.processor.JsonAnnotationProcessor
/// @author krab5
/// @version 1.0
package org.krab.json.annotation.processor.impl;