/* krab-json - <description>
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

/// Package containing the basics of JSON IO-ing: exporting with the [JsonExporter]
/// class and parsing with the [JsonParser] interface.
/// 
/// The [JsonExporter] class supports several _styles_ for JSON outputting, ranging
/// from compact to pretty.
/// 
/// The [JsonParser] interface is given a basic but reasonably good implementation
/// in `org.krab.json.impl.parsing`, supporting both _streaming_ and _bulk_ resource
/// access.
package org.krab.json.io;

