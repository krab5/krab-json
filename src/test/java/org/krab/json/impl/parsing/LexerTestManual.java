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
import java.io.StringReader;
import java.util.Scanner;

import org.krab.json.exception.JsonParseException;

public class LexerTestManual {
	private static TokenList lex(String input) throws IOException, JsonParseException {
		StringReader reader = new StringReader(input);
		BulkLexer lex = new BulkLexer(reader);
		lex.doLexing();
		
		reader.close();
		
		if (!lex.isDone())
			throw new RuntimeException("something went terribly wrong");
		
		return new TokenList(lex.getResult());
	}
	
	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		String line = null;
		
		while (scanner.hasNext()) {
			System.out.print(">>> ");
			System.out.flush();
			line = scanner.nextLine();
			try {
				System.out.println(lex(line));
			} catch (IOException e) {
				System.err.println("IOException caught: " + e.getMessage());
			} catch (JsonParseException e) {
				System.err.println("parse error: " + e.getMessage());
			}
		}
		
		System.out.println("bye.");
		scanner.close();
	}
}
