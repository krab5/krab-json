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
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

import org.krab.json.exception.JsonParseException;

/// Implementation of [Lexer] that performs "streaming" lexing; that is,
/// it lexes a token only when [#nextToken] is called.
/// 
/// This lexer is in fact the main implementation, since [BulkLexer] uses
/// it as well.
/// 
/// It is to be noted that the provided reader **must support the use of
/// [Reader.mark(int)][java.io.Reader#mark(int)] and [Reader.reset()][java.io.Reader#reset()]**
/// to work properly. Failure to provide these features will create spurious
/// unchecked exceptions.
/// 
/// @author krab5
/// @version 1.0
public class StreamingLexer implements Lexer {
	/// Set of characters counting as a "boundary", which ends a
	/// stream of characters (forming a number, typically)
	static final Set<Character> Boundaries = Set.of(
			',', ':', '[', ']', '{', '}'
		);
	
	/// Source of the lexer, as a context reader
	private ContextReader reader;
	
	
	/// Create a lexer using a source name and a source represented
	/// as a [Reader][java.io.Reader].
	/// 
	/// @param source source name to be used in error reporting
	/// @param reader resource to lex as a reader
	public StreamingLexer(String source, Reader reader) {
		this.reader = new ContextReader(source, reader);
	}
	
	/// Create a lexer using a source represented by a reader.
	/// A default name is generated for the source name.
	/// 
	/// @param reader resource to lex as a reader
	public StreamingLexer(Reader reader) {
		this.reader = new ContextReader(reader);
	}
	
	/// {@inheritDoc}
	@Override
	public String getSource() {
		return this.reader.getSource();
	}
	
	/// {@inheritDoc}
	/// 
	/// Each call to this method performs one or more reads on the underlying
	/// resource.
	@Override
	public Token nextToken() throws IOException, JsonParseException {
		int c = this.reader.read(true); // Outside of strings, spaces are ignored
		
		switch (c) {
			case '{': return new Token(Token.Type.OPEN_CURLY, this.reader.getLine(), this.reader.getColumn());
			case '}': return new Token(Token.Type.CLOSE_CURLY, this.reader.getLine(), this.reader.getColumn());
			case '[': return new Token(Token.Type.OPEN_BRACKET, this.reader.getLine(), this.reader.getColumn());
			case ']': return new Token(Token.Type.CLOSE_BRACKET, this.reader.getLine(), this.reader.getColumn());
			case ',': return new Token(Token.Type.COMMA, this.reader.getLine(), this.reader.getColumn());
			case ':': return new Token(Token.Type.COLON, this.reader.getLine(), this.reader.getColumn());
			case '"': {
				int currLine = this.reader.getLine();
				int currCol = this.reader.getColumn();
				return new Token(currLine, currCol, this.accumulateWholeString());
			}
			default: {
				int currLine = this.reader.getLine();
				int currCol  = this.reader.getColumn();
				if (Character.isDigit(c) || c == '-') {
					String number = "" + ((char) c) + this.accumulateUntilBoundary();
					
					try {
						// Trying to find the right type
						if (number.indexOf('.') >= 0 || number.indexOf('e') >= 0 || number.indexOf('E') >= 0) { // decimal
							BigDecimal decimal = new BigDecimal(number);
							
							if (new BigDecimal(decimal.doubleValue()).equals(decimal)) {
								// can the number be adequately represented by a double ?
								return new Token(currLine, currCol, Double.valueOf(decimal.doubleValue()));
							} else { // resorting to big decimal
								return new Token(currLine, currCol, decimal);
							}
						} else {
							if (Long.toString(Long.MAX_VALUE).length() - 1 <= number.length()) {
								// safe to store on a normal long
								return new Token(currLine, currCol, Long.parseLong(number));
							} else { // resorting to big integer
								return new Token(currLine, currCol, new BigInteger(number));
							}
						}
					} catch (NumberFormatException e) {
						this.throwParseException(currLine, currCol, "ill-formed number: " + number);
					}
				} else if (c == 't' || c == 'f') {
					String boolValue = "" + ((char) c) + this.reader.read(c == 't' ? 3 : 4);
					if ("true".equals(boolValue))
						return new Token(currLine, currCol, true);
					else if ("false".equals(boolValue))
						return new Token(currLine, currCol, false);
					else
						this.throwParseException(currLine, currCol, "unexpected free literal '" + ((char) c) + "'");
				} else if (c == 'n') {
					String nullValue = "" + ((char) c) + this.reader.read(3);
					if ("null".equals(nullValue))
						return new Token(Token.Type.NULL, this.reader.getLine(), this.reader.getColumn());
					else
						this.throwParseException(currLine, currCol, "unexpected free literal '" + ((char) c) + "'");
				} else if (c <= 0) {
					return new Token(Token.Type.END, this.reader.getLine(), this.reader.getColumn());
				} else {
					this.throwParseException("unexpected free literal '" + ((char) c) + "'");
				}
			}
		}
		
		return null;
	}
	
	/// Reads characters from the source and accumulate them until the read 
	/// character is a "boundary" or a whitespace. Boundaries are essentially
	/// JSON's structural tokens (colon, comma, etc.) and are given in [#Boundaries].
	/// 
	/// When the boundary/white space is read, it is put back in the stream (using
	/// `mark`/`reset`) so that the lexing can pick up at this point specifically.
	/// 
	/// @return the stream of character read until the boundary or white space (or
	///          end of stream)
	/// @throws IOException possibly thrown by reading the underlying resource
	private String accumulateUntilBoundary() throws IOException {
		StringBuilder result = new StringBuilder();
		this.reader.mark(2); // We need to mark once in case the next character is the boundary or EOS
		int c = this.reader.read();
		while (c > 0 && !Boundaries.contains((char) c) && !Character.isWhitespace(c)) {
			this.reader.mark(2);
			result.append((char) c);
			c = this.reader.read();
		}
		
		// this effectively moves the cursor back 1 character (because you have to
		// read the boundary to exit the loop but you want to parse it by its own right)
		if (c > 0)
			this.reader.reset();
		
		return result.toString();
	}
	
	/// Read a whole string delimited by double-quotes (except the one who are 
	/// escaped). The string is un-escaped before being returned, i.e. stuff like
	/// `\\`, `\\uXXXX`, `\\n` and so on are turned into their "real" character.
	/// This un-escaping follows the JSON standard, except that it allows ASCII
	/// character code points, with `\\xXX`.
	/// 
	/// @return the whole string lexed (without its delimiting double quotes and
	///         fully un-escaped)
	/// @throws IOException possibly thrown by reading the underlying resource
	/// @throws JsonParseException in case of ill-formed code points and of
	///         un-terminated string
	private String accumulateWholeString() throws IOException, JsonParseException {
		int currLine = this.reader.getLine();
		int currCol = this.reader.getColumn();
		String result = "";
		boolean escaping = false;
		int c = this.reader.read();
		while (c > 0 && (escaping || c != '"')) {
			if (!escaping && c == '\\') {
				escaping = true;
			} else {
				if (escaping) {
					if (c == 'u' || c == 'x') { //unicode or ASCII
						int point = 0;
						try {
							point = Integer.parseInt(this.reader.read(c == 'u' ? 4 : 2), 16);
						} catch (NumberFormatException e) {
							this.throwParseException("codepoint is ill-formed");
						}
						result += (char) point;
					} else if (c == 'n') {
						result += '\n';
					} else if (c == 't') {
						result += '\t';
					} else if (c == 'b') { 
						result += '\b';
					} else if (c == 'f') { 
						result += '\f';
					} else if (c == 'r') { 
						result += '\r';
					} else {
						result += (char) c;
					}
					escaping = false;
				} else {
					result += (char) c;
				}
			}
			c = this.reader.read();
		}
		
		if (c != '"') {
			this.throwParseException(currLine, currCol, "unclosed string");
		}
		
		return result;
	}
	
	/// Throws a parse exception with the given message and configured by the
	/// context's current source and cursor coordinates.
	/// 
	/// @param str message for the exception
	/// @throws JsonParseException the configured exception to be thrown
	private void throwParseException(String str) throws JsonParseException {
		throw new JsonParseException(
			this.reader.getSource(), this.reader.getLine(), this.reader.getColumn(), str);
	}
	
	/// Throws a parse exception with the given message and at the given 
	/// coordinates, rather than the one in the reader's context.
	/// 
	/// @param line line number of the character causing a problem
	/// @param column column number of the character causing a problem
	/// @param str exception message
	/// @throws JsonParseException the configured exception to be thrown
	private void throwParseException(int line, int column, String str) throws JsonParseException {
		throw new JsonParseException(
			this.reader.getSource(), line, column, str);
	}
}
