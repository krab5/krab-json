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
package org.krab.json.impl.parsing;

import java.io.IOException;

import org.krab.json.exception.JsonParseException;

/// Specifies a _lexer_ for JSON inputs. A lexer is an algorithm that
/// transforms a stream of characters into a stream of _tokens_. These
/// tokens are what is next parsed by the parser, to obtain the final
/// output (a JSON value, in our case).
/// 
/// In this case, lexers function a bit like _iterators_, in that the
/// parser will repeatedly call [#nextToken()] when it needs a new token
/// to parse. The lexer is the one doing the polling/reading of the source,
/// which is why [#nextToken()] may throw an [IOException][java.io.IOException].
/// 
/// @author krab5
/// @version 1.0
public interface Lexer {
	/// Get the source name associated with this lexer. This is used for
	/// error reporting, typically.
	/// 
	/// @return this lexer's source (the "origin" of the tokens)
	String getSource();
	
	/// Get the next token from the lexer, either by lexing the source
	/// or by returning a pre-lexed token.
	/// 
	/// @return next token in the token stream
	/// @throws IOException may be thrown when reading the source
	/// @throws JsonParseException may be thrown if the next token is ill-formed
	Token nextToken() throws IOException, JsonParseException;
}
