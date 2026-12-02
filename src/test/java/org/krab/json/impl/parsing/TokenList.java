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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/// A class representing a list of tokens, with specialized abilities.
/// 
/// @author krab5
/// @version 1.0
public class TokenList {
	private List<Token> content = new ArrayList<>();
	
	public TokenList(List<Token> content) {
		this.content = content;
	}
	
	public TokenList(Token... tokens) {
		this(List.of(tokens));
	}
	
	public int getSize() {
		return this.content.size();
	}
	
	public Token get(int i) {
		return this.content.get(i);
	}
	
	@Override
	public boolean equals(Object other) {
		return this == other || (other != null && (other instanceof TokenList)
			&& this.equals((TokenList) other));
	}
	
	public boolean equals(TokenList other) {
		if (this.content.size() == other.content.size()) {
			boolean result = true;
			for (int i = 0; i < this.content.size(); i++)
				result = result && this.content.get(i).equals(other.content.get(i));
			return result;
		}
		return false;
	}
	
	@Override
	public String toString() {
		return "[" +
			this.content.stream().map(Token::toString).collect(Collectors.joining(","))
			+ "]";
	}
}
