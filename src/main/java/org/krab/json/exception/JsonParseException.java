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
package org.krab.json.exception;

/// This exception represents a problem occurring during the parsing. It
/// may be caused by an unexpected token, a missing closing delimiter
/// (`"`, `]`, `}`) or a missing `:`, or failing to parse a number or
/// a boolean, typically.
/// 
/// For convenience, the exception is associated with informations such
/// as the source (file or other), as well as the line and column of the
/// "incident", for a more precise error reporting.
/// 
/// @author krab5
/// @version 1.0
public class JsonParseException extends Exception {

	/// Serial version number
	private static final long serialVersionUID = 2010588891786471020L;
	
	/// File which parsing has caused an exception to be raised
	private String file;
	
	/// Line in the file where the error is located
	private final int line,
	/// Column in the file where the error is located
	                  column;
	
	/// Constructs an instance based on the relevant information,
	/// including a [Throwable] that is the cause of that exception.
	/// 
	/// @param file source of the error
	/// @param line line number of the error in the source
	/// @param column column number of the error in the source
	/// @param message description of the error
	/// @param cause cause of the error
	public JsonParseException(String file, int line, int column, String message, Throwable cause) {
		super(message, cause);
		this.file = file;
		this.line = line;
		this.column = column;
	}
	
	/// Constructs an instance based on the relevant information,
	/// without outstanding cause.
	/// 
	/// @param file source of the error
	/// @param line line number of the error in the source
	/// @param column column number of the error in the source
	/// @param message description of the error
	public JsonParseException(String file, int line, int column, String message) {
		this(file, line, column, message, null);
	}
	
	/// Get the source from which the error is originating. This is
	/// typically a file name, but it is a free-form string (allowing one
	/// to describe the source when it is not a file).
	/// 
	/// @return source of the error
	public String getFile() {
		return this.file;
	}
	
	/// Get the line number at which the error occurred. Line numbers for
	/// error reporting purposes should start at 1.
	/// 
	/// @return the line coordinate of the error
	public int getLine() {
		return this.line;
	}
	
	/// Get the column number at which the error occurred. Column numbers
	/// for error reporting purposes should start at 1.
	/// 
	/// @return the column coordinate of the error
	public int getColumn() {
		return this.column;
	}
	
	/// {@inheritDoc}
	/// 
	/// The generated message looks like a classic compiler/parser message,
	/// something like:
	/// ```
	/// ...at <file>:<line>:<column>: <message>
	/// ...at source:4:51: something bad happened
	/// ```
	@Override
	public String getMessage() {
		StringBuilder builder = new StringBuilder();
		builder.append("at ");
		builder.append(this.file == null ? "<<??>>" : this.file);
		builder.append(":");
		builder.append(this.getLine());
		builder.append(":");
		builder.append(this.getColumn());
		builder.append(": ");
		builder.append(super.getMessage());
		return builder.toString();
	}
}
