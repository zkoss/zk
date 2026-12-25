/* B110_ZK_6375Test.java

	Purpose:

	Description:

	History:
		Fri Dec 25 00:25:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.zkoss.html.StyleSheet;
import org.zkoss.io.RepeatableReader;
import org.zkoss.io.WriterOutputStream;

public class B110_ZK_6375Test {
	@Test
	public void hrefStyleSheetKeepsMedia() {
		assertEquals("print", new StyleSheet("/a.css", "text/css", "print", false).getMedia());
	}

	@Test
	public void contentStyleSheetKeepsMedia() {
		assertEquals("print", new StyleSheet("body {}", "text/css", "print", true).getMedia());
	}

	@Test
	public void repeatableReaderKeepsCharset(@TempDir Path dir) throws IOException {
		Path file = Files.write(dir.resolve("a.txt"), "\u00e9".getBytes(StandardCharsets.ISO_8859_1));
		try (Reader reader = RepeatableReader.getInstance(file.toString(), "ISO-8859-1")) {
			assertEquals("\u00e9", new BufferedReader(reader).readLine());
		}
	}

	@Test
	public void writerOutputStreamKeepsRange() throws IOException {
		StringWriter out = new StringWriter();
		new WriterOutputStream(out).write("abcd".getBytes(StandardCharsets.UTF_8), 1, 2);
		assertEquals("bc", out.toString());
	}
}
