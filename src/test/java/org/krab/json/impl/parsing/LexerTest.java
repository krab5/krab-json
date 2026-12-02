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

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.krab.json.exception.JsonParseException;

/// Generic test case for testing a _lexer_ (i.e. any implementation of
/// [org.krab.json.impl.parsing.Lexer]. Lexer implementations should
/// be tested by subclassing this class.
/// 
/// The generic part comes from the [#makeLexer(Reader)] method, that
/// is to be implemented with providing the actual lexer implementation.
/// 
/// @author krab5
/// @version 1.0
public abstract class LexerTest {
	
	static Reader stringToReader(String input) {
		return new StringReader(input);
	}
	
	static Token tkn(Token.Type type) {
		return new Token(type, 0, 0);
	}
	
	static Token tkn(String str) {
		return new Token(0, 0, str);
	}
	
	static Token tkn(int val) {
		return new Token(0, 0, Integer.valueOf(val));
	}
	
	static Token tkn(boolean val) {
		return new Token(0, 0, val);
	}
	
	static Token tkn(double val) {
		return new Token(0, 0, Double.valueOf(val));
	}
	
	static TokenList allTokens(Lexer lx) throws IOException, JsonParseException {
		List<Token> tkns = new ArrayList<>();
		Token tkn;
		
		do {
			tkn = lx.nextToken();
			tkns.add(tkn);
		} while (!tkn.isEnd());
		
		return new TokenList(tkns);
	}
	
	static void assertSameTokens(TokenList expected, TokenList actual) {
		boolean sameSize = expected.getSize() == actual.getSize();
		boolean matching = true;
		int i;
		
		for (i = 0; i < expected.getSize() && i < actual.getSize() && matching; i++) {
			matching = expected.get(i).equals(actual.get(i));
		}
		
		i--;
		
		if (!sameSize && !matching)
			fail(String.format(
				"size of token lists mismatch (expected: %d, actual: %d) + "
			  + "token lists disagree at index %d (expected: %s, actual: %s)\n"
			  + "expected list: %s\n"
			  + "actual list  : %s"
				, expected.getSize(), actual.getSize(), i, expected.get(i), actual.get(i),
				  expected.toString(), actual.toString()));
		
		if (!matching)
			fail(String.format(
				"token lists disagree at index %d (expected: %s, actual: %s)\n"
			  + "expected list: %s\n"
			  + "actual list  : %s"
				, i, expected.get(i), actual.get(i), expected.toString(), actual.toString()));
		
		if (!sameSize)
			fail(String.format(
				"size of token lists mismatch (expected: %d, actual: %d)"
			  + "expected list: %s\n"
			  + "actual list  : %s"
				, expected.getSize(), actual.getSize(), expected.toString(), actual.toString()));
	}
	
	abstract Lexer makeLexer(Reader input);
	
	@Test
	public void sanityCheck() throws IOException {
		Reader rdr = stringToReader("abcdefghi");
		@SuppressWarnings("unused")
		Lexer lx = this.makeLexer(rdr);
		rdr.close();
	}
	
	@Test
	public void testLexingString() throws IOException, JsonParseException {
		Reader rdr = stringToReader("\"abc\"");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn("abc"), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingStringSpaces() throws IOException, JsonParseException {
		Reader rdr = stringToReader("\"  a  bc  \"");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn("  a  bc  "), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingStringEscape1() throws IOException, JsonParseException {
		Reader rdr = stringToReader("\"abc\\\"def\"");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn("abc\"def"), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingStringEscape2() throws IOException, JsonParseException {
		Reader rdr = stringToReader("\"abc\\n\\t\\\\\"");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn("abc\n\t\\"), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingStringUnicode() throws IOException, JsonParseException {
		Reader rdr = stringToReader("\"abc\\u0245\"");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn("abc\u0245"), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingInteger() throws IOException, JsonParseException {
		Reader rdr = stringToReader("123");
		Lexer lx = this.makeLexer(rdr);

		assertSameTokens(
				new TokenList(tkn(123), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingDecimal() throws IOException, JsonParseException {
		Reader rdr = stringToReader("5.647");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn(5.647), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingBoolean1() throws IOException, JsonParseException {
		Reader rdr = stringToReader("true");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn(true), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingBoolean2() throws IOException, JsonParseException {
		Reader rdr = stringToReader("false");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn(false), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}

	@Test
	public void testLexingBase1() throws IOException, JsonParseException {
		Reader rdr = stringToReader("{\"abc\":\"def\"}");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn(Token.Type.OPEN_CURLY), tkn("abc"), tkn(Token.Type.COLON),
						tkn("def"), tkn(Token.Type.CLOSE_CURLY), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingBase1ButWithSpaces() throws IOException, JsonParseException {
		Reader rdr = stringToReader("  {    \"abc\"   :     \"def    \"     }    ");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(tkn(Token.Type.OPEN_CURLY), tkn("abc"), tkn(Token.Type.COLON),
						tkn("def    "), tkn(Token.Type.CLOSE_CURLY), tkn(Token.Type.END)),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingBase2() throws IOException, JsonParseException {
		Reader rdr = stringToReader("""
				{ "abc" : [ 54, true, 6.7 ],
				  "def" : {
				    "ghi" : true,
				    "jkl" : 12 },
				  "mno" : false }
				""");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(
						tkn(Token.Type.OPEN_CURLY), tkn("abc"), tkn(Token.Type.COLON),
						tkn(Token.Type.OPEN_BRACKET), tkn(54), tkn(Token.Type.COMMA),
						tkn(true), tkn(Token.Type.COMMA), tkn(6.7), tkn(Token.Type.CLOSE_BRACKET),
						tkn(Token.Type.COMMA), tkn("def"), tkn(Token.Type.COLON), tkn(Token.Type.OPEN_CURLY),
						tkn("ghi"), tkn(Token.Type.COLON), tkn(true), tkn(Token.Type.COMMA),
						tkn("jkl"), tkn(Token.Type.COLON), tkn(12), tkn(Token.Type.CLOSE_CURLY),
						tkn(Token.Type.COMMA), tkn("mno"), tkn(Token.Type.COLON), tkn(false),
						tkn(Token.Type.CLOSE_CURLY), tkn(Token.Type.END)
					),
				allTokens(lx)
			);
	}
	
	@Test
	public void testLexingBase3() throws IOException, JsonParseException {
		Reader rdr = stringToReader("""
				[{"abc":"def","ghi":4},16,{"1":1}]
				""");
		Lexer lx = this.makeLexer(rdr);
		
		assertSameTokens(
				new TokenList(
						tkn(Token.Type.OPEN_BRACKET), tkn(Token.Type.OPEN_CURLY), tkn("abc"),
						tkn(Token.Type.COLON), tkn("def"), tkn(Token.Type.COMMA), tkn("ghi"),
						tkn(Token.Type.COLON), tkn(4), tkn(Token.Type.CLOSE_CURLY), tkn(Token.Type.COMMA),
						tkn(16), tkn(Token.Type.COMMA), tkn(Token.Type.OPEN_CURLY), tkn("1"),
						tkn(Token.Type.COLON), tkn(1), tkn(Token.Type.CLOSE_CURLY), tkn(Token.Type.CLOSE_BRACKET),
						tkn(Token.Type.END)
					),
				allTokens(lx)
			);
	}
	
	// TODO: test exceptions

}
