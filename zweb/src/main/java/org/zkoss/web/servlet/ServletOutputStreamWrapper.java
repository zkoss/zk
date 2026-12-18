/* ServletOutputStreamWrapper.java

	Purpose:
		
	Description:
		
	History:
		Mon Jan 17 14:08:22     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.servlet;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;

import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;

import org.zkoss.io.WriterOutputStream;

/**
 * A facade of OutputStream for implementing ServletOutputStream.
 *
 * @author tomyeh
 */
public class ServletOutputStreamWrapper extends ServletOutputStream {
	private final OutputStream _stream;

	/** Returns a facade of the specified stream.
	 * @param stream the stream to wrap. If it is a
	 * {@link ServletOutputStream}, it is returned directly.
	 * @return a facade of the stream
	 * @throws IllegalArgumentException if stream is null
	 */
	public static ServletOutputStream getInstance(OutputStream stream) {
		if (stream instanceof ServletOutputStream)
			return (ServletOutputStream) stream;
		return new ServletOutputStreamWrapper(stream);
	}

	/** Returns a facade of the specified writer.
	 *
	 * @param writer the writer to write to
	 * @param charset the charset. If null, "UTF-8" is assumed.
	 * @return a facade of the writer
	 * @throws IllegalArgumentException if writer is null
	 */
	public static ServletOutputStream getInstance(Writer writer, String charset) {
		return new ServletOutputStreamWrapper(writer, charset);
	}

	private ServletOutputStreamWrapper(OutputStream stream) {
		if (stream == null)
			throw new IllegalArgumentException("null");
		_stream = stream;
	}

	/** Constructs a facade of the specified writer.
	 * The bytes written to it are decoded with the charset and written
	 * to the writer. A non-ASCII character is guaranteed to be decoded correctly
	 * only if it takes two or three bytes in "UTF-8" (case-sensitive), or two
	 * bytes starting with 0x80 or above in another charset (e.g., Big5).
	 * @param writer the writer to write to
	 * @param charset the charset. If null, "UTF-8" is assumed.
	 * @throws IllegalArgumentException if writer is null
	 */
	public ServletOutputStreamWrapper(Writer writer, String charset) {
		if (writer == null)
			throw new IllegalArgumentException("null");

		_stream = new WriterOutputStream(writer, charset);
	}

	public void write(int b) throws IOException {
		_stream.write(b);
	}

	public void flush() throws IOException {
		_stream.flush();
		super.flush();
	}

	public void close() throws IOException {
		_stream.close();
		super.close();
	}

	/** Always returns false: this facade doesn't support non-blocking I/O.
	 */
	public boolean isReady() {
		return false;
	}

	/** Not supported.
	 * @throws UnsupportedOperationException always
	 */
	public void setWriteListener(WriteListener writeListener) {
		throw new UnsupportedOperationException();
	}
}
