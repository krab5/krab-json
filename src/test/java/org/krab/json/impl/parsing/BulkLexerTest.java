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

import java.io.Reader;

/// Implementation of the generic [LexerTest] test cases for
/// [org.krab.json.impl.parsing.BulkLexer].
/// 
/// @author krab5
/// @version 1.0
public class BulkLexerTest extends LexerTest {

	@Override
	Lexer makeLexer(Reader input) {
		return new BulkLexer(input);
	}

}
