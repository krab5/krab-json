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

/// This package defines a form of "reflexive" API for handling Java objects
/// represented by JSON values in an closely woven way.
/// 
/// Concretely, a Java object (or _support_) and a JSON value can be tied together
/// to form a _node_. The node can then be "visited" by addressing it like you would
/// a JSON value, through the `get` methods.
/// 
/// Each time you go down in the object hierarchy, you obtain a new node that ties
/// a Java object and a JSON value; this means you may use JSON schemes to access
/// a tree-like object structure (as obtained when using [@JsonRecord][org.krab.json.annotation.JsonRecord]),
/// instead of using the specific getters of the object involved.
/// 
/// Of course, this ceases to work when the support and the value are _inconsistent_ (i.e.,
/// the JSON value is not a "faithful" representation of the support Java object). Consistency
/// is **not** enforced by the API, as it would be needlessly complicated. Inconsistent nodes
/// may lead to fatal runtime errors.
///  
/// Moreover, accessing elements that do not exist will result in a [JsonSchemaException][org.krab.json.exception.JsonSchemaException]
/// being thrown.
/// 
/// @author krab5
/// @version 1.0
/// @since 1.1
package org.krab.json.reflect;
