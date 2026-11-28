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

/// Convenient [Reader][java.io.Reader] wrapper that keeps track of the
/// coordinates of the "cursor" in the resource being read (i.e., line
/// and column). This greatly eases error reporting.
/// 
/// @author krab5
/// @version 1.0
class ContextReader {
	/// The underlying reader
	private Reader reader;
	
	/// Source's name
	private final String source;
	
	/// Reader's current line (starting at 1)
	private int line = 1,
	/// Reader's current column (starting at 2)
			    column = 1;
	
	/// Stores the line of the marked position in case of reset
	private int markedLine,
	/// Stores the column of the marked position in case of reset
	            markedColumn;
	
	
	/// Construct an instance based on the given source name and underlying
	/// reader. The reader is assigned to the attribute directly, so care
	/// should be taken to avoid it being read outside of this class.
	/// 
	/// @param source source name for the context
	/// @param reader underlying resource
	public ContextReader(String source, Reader reader) {
		this.source = source;
		this.reader = reader;
	}
	
	/// Construct an instance with the given underlying resource and a default
	/// source name of `<<??>>`.
	/// 
	/// @param reader underlying resource
	public ContextReader(Reader reader) {
		this("<<??>>", reader);
	}
	
	
	/// Read on character from the reader, and update the context accordingly.
	/// Reading a new line character increments the context's line number and
	/// resets the column to 1; reading any other character increments the columns
	/// by 1.
	/// 
	/// @return character read from the reader
	/// @throws IOException thrown by the underlying reader when performing [Reader.read()][java.io.Reader#read()]
	public int read() throws IOException {
		int c =  this.reader.read();
		
		if (c == '\n') {
			this.line++;
			this.column = 1;
		} else {
			this.column++;
		}
		
		return c;
	}
	
	/// Read a character, potentially ignoring any space before it.
	/// The instance's context is still update normally (i.e., counting
	/// the spaces until the read character). If the end of file is
	/// reached without reading any non-space character, it is simply
	/// returned.
	/// 
	/// @param ignoringSpaces should the spaces be ignored
	/// @return next character, either non-space if `ignoringSpaces` is true,
	///         or the one [#read()] would normally return
	/// @throws IOException thrown by the underlying reader when performing [Reader.read()][java.io.Reader#read()]
	public int read(boolean ignoringSpaces) throws IOException {
		int c = this.read();
		if (ignoringSpaces) {
			while (c > 0 && Character.isWhitespace(c)) {
				c = this.read();
			}
		}
		return c;
	}
	
	/// Read a given number of characters from the resource. If the
	/// number of read character were to exceed what can be read
	/// from the source, end of file characters will just be added
	/// to the resulting string.
	/// 
	/// @param number number of characters to read
	/// @return a string of size `number` (hopefully) corresponding to 
	///         the characters read from the source
	/// @throws IOException thrown by the underlying reader when performing [Reader.read()][java.io.Reader#read()]
	public String read(int number) throws IOException {
		String result = "";
		for (int i = 0; i < number; i++)
			result += (char) this.read();
		return result;
	}
	
	/// Move the reader's "cursor" forward a given number of characters.
	/// If the cursor crosses the end of file threshold, the next character
	/// returned by [#read()] will still be an end of file.
	/// 
	/// @param number number of characters to skip
	/// @throws IOException throws by the underlying reader when performing [Reader.read()][java.io.Reader#read()]
	public void skip(int number) throws IOException {
		for (int i = 0; i < number; i++)
			this.read();
	}
	
	/// _Mark_ a position in the reader with the given maximum number of
	/// characters before the mark is "forgotten" (invalidated). This allows the reader
	/// to be reset back to a previous state, which greatly simplified efficient
	/// lexing.
	/// 
	/// Of course, the context is also stored in case of reset.
	/// 
	/// @param maxread number of characters to be read before the mark is "invalidated"
	/// @throws IOException thrown by the underlying call to [Reader.mark(int)][java.io.Reader#mark(int)],
	///         which may happen (among other reasons) because the feature is not supported
	public void mark(int maxread) throws IOException {
		this.reader.mark(maxread);
		this.markedLine = this.line;
		this.markedColumn = this.column;
	}
	
	/// Reset the reader to the previously marked position, and re-establish the stored
	/// marked context.
	/// 
	/// @throws IOException thrown by the underlying call to [Reader.reset()][java.io.Reader#reset()],
	///         which may happen because there were no previous mark or the previous mark was invalidated
	public void reset() throws IOException {
		this.reader.reset();
		this.line = this.markedLine;
		this.column = this.markedColumn;
	}
	
	
	/// Get the context's current source.
	/// 
	/// @return the context's source
	public String getSource() {
		return this.source;
	}
	
	/// Get the context's current line coordinate.
	/// 
	/// @return the context's line number
	public int getLine() {
		return this.line;
	}
	
	/// Get the context's current column coordinate.
	/// 
	/// @return the context's column number
	public int getColumn() {
		return this.column;
	}
}
