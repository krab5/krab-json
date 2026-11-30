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
package org.krab.json.impl.parsing;

import java.math.BigDecimal;

/// This class represents a token obtained from lexing with a lexer. 
/// This is essentially a variant type, that may contain either nothing, a 
/// string, a boolean or a number.
/// 
/// Tokens are associated with the coordinates of the first character composing
/// them in the character stream, which greatly improves error reporting.
/// 
/// @author krab5
/// @version 1.0
public class Token {
	/// Token type
	public static enum Type {
		/// Opening curly bracket `{`
		OPEN_CURLY,
		/// Closing curly bracket `}`
		CLOSE_CURLY,
		/// Opening square bracket `[`
		OPEN_BRACKET,
		/// Closing square bracket `]`
		CLOSE_BRACKET,
		/// Colon `:`
		COLON,
		/// Comma `,`
		COMMA,
		/// A string (un-escaped, without the delimiting double-quotes)
		STRING,
		/// A boolean (either literals `true` or `false`)
		BOOLEAN,
		/// A number (a string of digits with possible period and exponent marker)
		NUMBER,
		/// The literal `null`
		NULL,
		/// The end of the stream of tokens
		END
	}
	
	/// This token's type
	private final Type tokenType;
	
	/// This token's line number
	private final int tokenLine;
	
	/// This token's column number
	private final int tokenColumn;
	
	// Variant part
	/// Possible string content of the token
	private final String strContent;
	
	/// Possible boolean content of the token
	private final Boolean boolContent;
	
	/// Possible number content of the token
	private final Number numContent;
	
	
	/// Create a token from its type, coordinates, string content,
	/// boolean content and number content.
	/// 
	/// @param tt token type
	/// @param l token line number
	/// @param c token column number
	/// @param strct string content
	/// @param boolct boolean content
	/// @param numct number content
	public Token(Type tt, int l, int c,
			String strct, Boolean boolct, Number numct) {
		this.tokenType = tt;
		this.tokenLine = l;
		this.tokenColumn = c;
		this.strContent = strct;
		this.boolContent = boolct;
		this.numContent = numct;
	}
	
	/// Create a token from its type and its coordinates; all contents
	/// are set to `null`. This is used for tokens that have no
	/// contents (i.e., structural symbols).
	/// 
	/// @param tt token type
	/// @param l token line number
	/// @param c token column number
	public Token(Type tt, int l, int c) {
		this(tt, l, c, null, null, null);
	}
	
	/// Create a string token from its coordinates and string content.
	/// The resulting token type is always [Type#STRING], and other contents
	/// are set to `null`
	/// 
	/// @param l token line number
	/// @param c token column number
	/// @param value string content
	public Token(int l, int c, String value) {
		this(Type.STRING, l, c, value, null, null);
	}
	
	/// Create a boolean token from its coordinates and boolean content.
	/// The resulting token type is always [Type#BOOLEAN], and other
	/// contents are set to `null`.
	/// 
	/// @param l token line number
	/// @param c token column number
	/// @param value boolean content
	public Token(int l, int c, boolean value) {
		this(Type.BOOLEAN, l, c, null, value, null);
	}
	
	/// Create a number token from its coordinates and number content.
	/// The resulting token type is always [Type#NUMBER], and other
	/// contents are set to `null`.
	/// 
	/// @param l token line number
	/// @param c token column number
	/// @param value number content
	public Token(int l, int c, Number value) {
		this(Type.NUMBER, l, c, null, null, value);
	}
	
	/// Get this token's type.
	/// 
	/// @return token type
	public Type getTokenType() {
		return this.tokenType;
	}
	
	/// Get this token's line coordinate.
	/// 
	/// @return token line number
	public int getTokenLine() {
		return this.tokenLine;
	}
	
	/// Get this token's column coordinate.
	/// 
	/// @return token column number
	public int getTokenColumn() {
		return this.tokenColumn;
	}
	
	/// Return the string content of this token.
	/// 
	/// @return this token's string content
	/// @throws TokenConversionException thrown if this token does not have
	///            a string content (which should not happen if the client is
	///            correctly written)
	public String asString() {
		if (this.strContent == null)
			throw new TokenConversionException(this, Type.STRING);
		return this.strContent;
	}
	
	/// Return the boolean content of this token.
	/// 
	/// @return this token's boolean content
	/// @throws TokenConversionException thrown if this token does not have
	///            a boolean content (which should not happen if the client is
	///            correctly written)
	public boolean asBoolean() {
		if (this.boolContent == null)
			throw new TokenConversionException(this, Type.BOOLEAN);
		return this.boolContent;
	}
	
	/// Return the number content of this token.
	/// 
	/// @return this token's number content
	/// @throws TokenConversionException thrown if this token does not have
	///            a number content (which should not happen if the client is
	///            correctly written)
	public Number asNumber() {
		if (this.numContent == null)
			throw new TokenConversionException(this, Type.NUMBER);
		return this.numContent;
	}
	
	/// Test if the token is the end of stream.
	/// 
	/// @return true iff the token's type is [Type#END]
	public boolean isEnd() {
		return this.tokenType == Type.END;
	}
	
	/// {@inheritDoc}
	@Override
	public String toString() {
		String result = "<<" + this.tokenType.name()
			+ ",(" + this.tokenLine + "," + this.tokenColumn + ")";
		
		if (this.strContent != null)
			result += "[\"" + this.strContent + "\"]";
		if (this.boolContent != null)
			result += "[" + this.boolContent + "]";
		if (this.numContent != null)
			result += "[" + this.numContent + "]";
		
		result += ">>";
		return result;
	}
	
	/// {@inheritDoc}
	/// 
	/// This equality function is mostly for _testing_ purposes and is not
	/// (and should not be) used by any part of the main module.
	@Override
	public boolean equals(Object obj) {
		return this == obj || (obj != null && (obj instanceof Token tkn) &&
			this.equals(tkn));
	}
	
	/// Specialized version of equality when the other object is a token.
	/// 
	/// Token equality **ignores context** (line and column), and check
	/// for the equality of the tokens' content, when it is not null
	/// (and check if they have the same type, obviously).
	/// 
	/// @param tkn the other token to check against
	/// @return true iff this and tkn are semantically the same
	public boolean equals(Token tkn) {
		boolean result = (this.tokenType == tkn.tokenType);
		
		if (this.strContent != null)
			result = result && this.strContent.equals(tkn.strContent);
		if (this.boolContent != null)
			result = result && this.boolContent.equals(tkn.boolContent);
		if (this.numContent != null) // this very inelegant but equality is used for tests only
			result = result && new BigDecimal(this.numContent.toString())
				.equals(new BigDecimal(tkn.numContent.toString()));
		
		return result;
	}
}
