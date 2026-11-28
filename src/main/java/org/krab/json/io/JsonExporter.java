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
package org.krab.json.io;

import java.io.IOException;
import java.io.Writer;

import org.krab.json.*;

/// Utility class to export a JSON value to a sink provided as a [Writer][java.io.Writer].
/// 
/// This exporter supports 3 "styles":
///   - [Style#COMPACT] (the default), where the resulting string is devoid of any space
///     (except inside strings, of course)
///   - [Style#SPACED], where the resulting string is put on one line but tokens are
///     adequately spaced
///   - [Style#PRETTY], where the JSON is spaced and expanded on multiple lines, as
///     a way to pretty-print a value for debug purposes, typically
/// 
/// In any style, the output of the exporter should be successfully parse-able by any 
/// JSON parser, and the parsing should yield the exact same object given as input of
/// the exporter.
/// 
/// "Adequately spaced" means: spaces around colons, space after commas, space after 
/// opening curly brackets and before closing curly brackets.
/// 
/// @author krab5
/// @version 1.0
public class JsonExporter {
	/// Styles for the exporter
	public static enum Style {
		/// The output will not contain any space exception inside strings.
		/// This is the most compact way possible of outputting a JSON.
		COMPACT,
		/// The output will be only one line, but elements will be spaced
		/// adequately.
		SPACED,
		/// The output will be put on multiple lines and space adequately.
		PRETTY
	}
	
	/// Writer to which the JSON string must be written
	private Writer writer;
	
	/// Value to be written
	private JsonValue value;
	
	
	/// Exporter's style ([Style#COMPACT] by default)
	private Style style = Style.COMPACT;
	
	/// Exporter's newline sequence (`\\n` by default)
	private CharSequence newline = "\n";
	
	
	/// Exporter's current indent level (for the pretty style)
	private int indent = 0;
	
	
	/// Create an exporter from its target writer and with its input
	/// value.
	/// 
	/// @param writer the writer to output the value to
	/// @param value the value to be output
	public JsonExporter(Writer writer, JsonValue value) {
		this.writer = writer;
		this.value = value;
	}
	
	/// Set the style of this exporter. This method returns the exporter
	/// in order to chain other setters, _builder-style_.
	/// 
	/// @param style this exporter's style
	/// @return this exporter
	public JsonExporter setStyle(Style style) {
		this.style = style;
		return this;
	}
	
	/// Set the new line sequence of this exporter. This method returns the exporter
	/// in order to chain other setters, _builder-style_.
	/// 
	/// @param nl the new line sequence to be used
	/// @return this exporter
	public JsonExporter setNewline(CharSequence nl) {
		this.newline = nl;
		return this;
	}
	
	
	/// Export the value held by this exporter to the writer held
	/// by this exporter.
	/// 
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	public void export() throws IOException {
		try {
			this.exportValue(this.value);
			this.newline();
			this.writer.flush();
		} catch (IOException e) {
			throw e;
		} catch (Throwable e) {
			throw new RuntimeException("unexpected exception " + e.getClass(), e);
		}
	}
	
	/// Export a string.
	/// 
	/// @param value the string to be exported
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void exportValue(JsonString value) throws IOException {
		this.outputString(value.getValue());
	}
	
	/// Export a number.
	/// 
	/// @param value the number to be exported
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void exportValue(JsonNumber value) throws IOException {
		this.writer.append(value.getValue().toString());
	}
	
	/// Export a boolean.
	/// 
	/// @param value the boolean to be exported
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void exportValue(JsonBoolean value) throws IOException {
		this.writer.append(Boolean.toString(value.getValue()));
	}
	
	/// Export an array.
	/// 
	/// @param value the array to be exported
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void exportValue(JsonArray value) throws IOException {
		this.writer.append('[');
		this.indent++;
		this.newline();
		this.indent();
		
		for (int i = 0; i < value.getSize(); i++) {
			this.exportValue(value.get(i));
			
			if (i < value.getSize() - 1) {
				this.writer.append(',');
				this.space();
				this.newline();
				this.indent();
			}
		}
		
		this.indent--;
		this.newline();
		this.indent();
		this.writer.append(']');
	}
	
	/// Export an object.
	/// 
	/// @param value the object to be exported
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void exportValue(JsonObject value) throws IOException {
		this.writer.append('{');
		this.space();
		this.indent++;
		this.newline();
		this.indent();
		
		var it = value.keyList().iterator();
		
		while (it.hasNext()) {
			String key = it.next();
			this.outputString(key);
			this.space();
			this.writer.append(':');
			this.space();
			this.exportValue(value.get(key));
			
			if (it.hasNext()) {
				this.writer.append(',');
				this.space();
				this.newline();
				this.indent();
			}
		}

		this.indent--;
		this.space();
		this.newline();
		this.indent();
		this.writer.append('}');
	}
	
	/// Export null.
	/// 
	/// @param value null
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void exportValue(JsonNull value) throws IOException {
		this.writer.append("null");
	}
	
	/// Export a value, by identifying its type and calling the appropriate
	/// `exportValue` method.
	/// 
	/// @param value the value to be exported
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void exportValue(JsonValue value) throws IOException {
		switch (value) {
			case JsonString  str  -> this.exportValue(str);
			case JsonBoolean bool -> this.exportValue(bool);
			case JsonNumber  dec  -> this.exportValue(dec);
			case JsonArray   arr  -> this.exportValue(arr);
			case JsonObject  obj  -> this.exportValue(obj);
			case JsonNull    nul  -> this.exportValue(nul);
			default ->
				throw new RuntimeException("unsupported JSON value type " + value.getClass());
		}
	}
	
	
	/// Print out a new line (or none if the style is not pretty).
	/// 
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void newline() throws IOException {
		if (this.style == Style.PRETTY)
			this.writer.append(this.newline);
	}
	
	/// Print out a space (only if the style is not compact).
	/// 
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void space() throws IOException {
		if (this.style != Style.COMPACT)
			this.writer.append(' ');
	}
	
	/// Print out an indent of 3 spaces (only if the style is pretty).
	/// 
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void indent() throws IOException {
		if (this.style == Style.PRETTY) {
			for (int i = 0; i < this.indent; i++)
				this.writer.append("  ");
		}
	}

	/// Output a string, which includes "re-escaping" it (so that when it is
	/// parsed it is de-escaped).
	/// 
	/// @param value string to re-escape
	/// @throws IOException possibly thrown by [Writer.append][java.io.Writer#append]
	private void outputString(String value) throws IOException {
		this.writer.append('"');
		for (char c : value.toCharArray()) {
			switch (c) {
				case '\n' -> this.writer.append("\\n");
				case '\r' -> this.writer.append("\\r");
				case '\b' -> this.writer.append("\\b");
				case '\f' -> this.writer.append("\\f");
				case '\t' -> this.writer.append("\\t");
				case '\\' -> this.writer.append("\\\\");
				case '"' -> this.writer.append("\\\"");
				default -> this.writer.append(c);
			}
		}
		this.writer.append('"');
	}
	
	
}
