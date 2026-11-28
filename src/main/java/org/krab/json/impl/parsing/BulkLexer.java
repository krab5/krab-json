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
import java.io.Reader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.krab.json.exception.JsonParseException;

/// An implementation of [Lexer] that grabs all the tokens from the
/// source, then release them using an iterator when calling [#nextToken].
/// 
/// This implementation is presumably not as efficient in memory, but
/// much more in term of raw time complexity (`nextToken()` is O(1)).
/// For JSON inputs that are not 10Go though, I do not think you will
/// really see the difference.
/// 
/// Apart from that fact, the tokens obtained with this parser are
/// absolutely the same as the one obtained using [StreamingLexer] (there
/// are not a lot of ways to parse a JSON anyway).
/// 
/// Nonetheless, the implementation is useful when you need to release
/// the input resource quickly.
/// 
/// @author krab5
/// @version 1.0
public class BulkLexer implements Lexer {
	/// The full list of tokens obtained by lexing the input reader
	private List<Token> tokens = new ArrayList<>();
	
	/// The iterator on the list of tokens, used for [#nextToken]
	private Iterator<Token> iterator;
	
	
	/// Is the lexing done (which it is after the first call to [#nextToken])
	private boolean done = false;
	
	
	/// Source name (for error reporting)
	private final String source;
	
	/// Source, as a [java.io.Reader]
	private Reader reader;
	
	
	/// Create a lexer based on the source name and the source as a [java.io.Reader].
	/// 
	/// **The given reader _must_ implement the [Reader.mark(int)][java.io.Reader#mark(int)]
	/// and the [Reader.reset()][java.io.Reader#reset()] methods, as it is used during
	/// the lexing. Failure to meat this requirement will possibly result in a [IOException][java.io.IOException]
	/// being thrown!**
	/// 
	/// A lot of standard readers implement these methods, like [BufferedReader][java.io.BufferedReader]
	/// for instance.
	/// 
	/// @param source source name being lexed
	/// @param reader source as a reader object
	public BulkLexer(String source, Reader reader) {
		this.source = source;
		this.reader = reader;
	}
	
	/// Create a lexer based on the reader, with a default source name of `<<??>>`.
	/// 
	/// @param reader source as a reader object
	public BulkLexer(Reader reader) {
		this("<<??>>", reader);
	}
	
	
	/// {@inheritDoc}
	@Override
	public String getSource() {
		return this.source;
	}
	
	
	/// {@inheritDoc}
	/// 
	/// The first call to this method triggers the full lexing (if it was
	/// not done before) of the source; subsequent calls just return the 
	/// next token among what was lexed, meaning their complexity will be O(1).
	@Override
	public Token nextToken() throws IOException, JsonParseException {
		if (!this.done)
			this.doLexing();
		return iterator.next();
	}
	
	/// Retrieve all the tokens lexed by the lexer as a list. If the
	/// lexer is not done, this method is meaningless.
	/// 
	/// The list is return as a copy of the internal attribute, to 
	/// avoid interference.
	/// 
	/// @return list of tokens lexed by the lexer
	public List<Token> getResult() {
		return List.copyOf(this.tokens);
	}
	
	/// Returns true if the lexing was entirely done.
	/// 
	/// @return true iff the lexing has completed
	public boolean isDone() {
		return this.done;
	}
	
	
	/// Perform the actual lexing. The implementation uses a [StreamingLexer],
	/// but eats all the token in one go instead of returning them on by one.
	/// 
	/// After a call to this method, the input reader may safely be closed (this
	/// will not impair any call to [#nextToken]), meaning critical resources may
	/// be freed. **It is the user's responsibility to close the reader given to
	/// this lexer.**
	/// 
	/// @throws IOException possibly thrown by reading the source with [Reader.read][java.io.Reader#read]
	/// @throws JsonParseException when a syntax error (invalid token) was found during lexing
	public void doLexing() throws IOException, JsonParseException {
		if (this.done)
			return;
		
		StreamingLexer lex = new StreamingLexer(this.reader);
		
		Token tkn;
		do {
			tkn = lex.nextToken();
			this.tokens.add(tkn);
		} while (!tkn.isEnd());
		
		this.done = true;
		this.iterator = this.tokens.iterator();
	}
}
