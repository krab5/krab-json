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
package org.krab.json.io;

import java.io.IOException;

import org.krab.json.JsonValue;
import org.krab.json.exception.JsonParseException;

/// Interface specifying a parser. A parser is something that parses,
/// i.e., that takes some input somewhere and outputs a valid [JsonValue][org.krab.json.JsonValue].
/// 
/// Implementations are responsible for handling resource management (i.e.,
/// reading a file or an HTTP response or a string or whatever). For this purpose
/// the [#parse()] method allows an [IOException][java.io.IOException] to be thrown.
/// 
/// A parser may have two modes or types: _streaming_, where the file is being parsed
/// bit by bit, or _bulk_ where the entire file is parsed in one go.
/// 
/// @author krab5
/// @version 1.0
public interface JsonParser {
	/// Parser type
	public static enum Type {
		/// Streaming parser, where the possible resource is read bit by bit
		/// as the parser builds the value
		STREAMING,
		/// Bulk parser, where the entire file is read and turned into a value
		BULK
	}
	
	/// Perform the parsing. This may include reading the resource and other
	/// logistics handling.
	/// 
	/// @return the value obtained by using this parser
	/// @throws IOException possibly thrown when handling the underlying resource (if any)
	/// @throws JsonParseException possibly thrown if the JSON is incorrect (missing matching
	///         delimiter, invalid token, etc.)
	JsonValue parse() throws IOException, JsonParseException;
}
