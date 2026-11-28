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

/// This package contains this library's default implementation for JSON
/// parsers. The default parser [Parser] odes a reasonable job at eating
/// JSON sources, through either a streaming or bulk lexer ([StreamingLexer]
/// and [BulkLexer] respectively).
/// 
/// The parser is also coded with proper error reporting in mind, as lexed
/// tokens and parsing constructs are associated with file coordinates, 
/// precisely pinpointing error sources.
/// 
/// Other than that, the parser is fully compliant with the spec, and parsing
/// that does not throw an exception results in a well-formed JSON value.
/// 
/// @author krab5
/// @version 1.0
package org.krab.json.impl.parsing;

