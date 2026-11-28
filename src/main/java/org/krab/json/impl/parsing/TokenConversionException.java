package org.krab.json.impl.parsing;

/// Unchecked exception corresponding to a problem of token conversion,
/// i.e., trying to retrieve a value of type A when the token has a value
/// of type B.
/// 
/// The exception is unchecked because this has to come from a programming
/// mistake! Token type must be checked before any other operation.
/// 
/// @author krab5
/// @version 1.0
public class TokenConversionException extends RuntimeException {

	/// Exception serialization version number
	private static final long serialVersionUID = 6809167288199227552L;
	
	/// Guilty token; the one that was being converted
	private final Token token;
	
	/// Type to which the token was being converted
	private final Token.Type type;
	
	/// Create an exception from the guilty token and the target type.
	/// 
	/// @param token token that was being converted
	/// @param type type toward which `token` was being converted
	public TokenConversionException(Token token, Token.Type type) {
		super(String.format("cannot convert token %s to type %s"
			, token.toString(), type.name()));
		this.token = token;
		this.type = type;
	}
	
	/// REturn the guilty token associated with this exception.
	/// 
	/// @return token that was being converted
	public Token getToken() {
		return this.token;
	}
	
	/// Return the type towards which the token was being converted.
	/// 
	/// @return type of the expected token
	public Token.Type getType() {
		return this.type;
	}
}
