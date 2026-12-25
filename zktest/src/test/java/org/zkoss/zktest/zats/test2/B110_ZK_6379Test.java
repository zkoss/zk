/* B110_ZK_6379Test.java

		Purpose:

		Description:

		History:
				Fri Dec 25 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletContext;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.zkoss.web.util.resource.ServletContextLocator;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.metainfo.ComponentInfo;
import org.zkoss.zk.ui.metainfo.NodeInfo;
import org.zkoss.zk.ui.metainfo.PageDefinition;
import org.zkoss.zk.ui.metainfo.PageDefinitions;
import org.zkoss.zk.ui.metainfo.Property;
import org.zkoss.zk.ui.metainfo.TextInfo;
import org.zkoss.zk.ui.util.Configuration;

public class B110_ZK_6379Test {
	private static final String TEXT = "\u4e2d\u6587 caf\u00e9";

	@Test
	public void declaredEncoding(@TempDir Path dir) throws Exception {
		byte[] page = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>\n<zk><label value=\"caf\u00e9\"/></zk>"
				.getBytes(StandardCharsets.ISO_8859_1);
		List<String> values = values(loadPage(dir, "x.zul", page));
		assertTrue(values.contains("caf\u00e9"), values.toString());
	}

	@Test
	public void zhtmlPage(@TempDir Path dir) throws Exception {
		byte[] page = ("<html><body><span>" + TEXT + "</span></body></html>").getBytes(StandardCharsets.UTF_8);
		List<String> values = values(loadPage(dir, "x.zhtml", page));
		assertTrue(values.contains(TEXT), values.toString());
	}

	@Test
	public void platformCharset(@TempDir Path dir) throws Exception {
		String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
		Process child = new ProcessBuilder(java, "-Dfile.encoding=windows-1252", "-cp",
				System.getProperty("java.class.path"), Child.class.getName(), dir.toString())
				.redirectErrorStream(true).start();
		String output = new String(child.getInputStream().readAllBytes(), StandardCharsets.ISO_8859_1);
		child.waitFor();
		List<String> lines = Arrays.asList(output.split("\\R"));
		assertAll(
				() -> assertTrue(lines.contains("charset\twindows-1252"), output),
				() -> assertTrue(lines.contains("zul\t" + escape(TEXT)), output));
	}

	public static class Child {
		public static void main(String[] args) throws Exception {
			Path dir = Paths.get(args[0]);
			System.out.println("charset\t" + Charset.defaultCharset().name());
			byte[] page = ("<zk><label value=\"" + TEXT + "\"/></zk>").getBytes(StandardCharsets.UTF_8);
			for (String value : values(loadPage(dir, "x.zul", page)))
				System.out.println("zul\t" + escape(value));
		}
	}

	private static PageDefinition loadPage(Path dir, String name, byte[] page) throws Exception {
		Files.write(dir.resolve(name), page);
		ServletContext ctx = servletContext(dir, name);
		return PageDefinitions.getPageDefinition(webApp(ctx), new ServletContextLocator(ctx), "/" + name);
	}

	// getRealPath names a missing file, so the page is loaded by the ZK-1132 fallback, as from a web-fragment jar
	private static ServletContext servletContext(Path dir, String name) {
		Path file = dir.resolve(name);
		return proxy(ServletContext.class, (proxy, method, args) -> {
			switch (method.getName()) {
			case "getRealPath":
				return dir.resolve("missing").resolve(name).toString();
			case "getResource":
				return ("/" + name).equals(args[0]) ? file.toUri().toURL() : null;
			case "getResourceAsStream":
				return ("/" + name).equals(args[0]) ? new ByteArrayInputStream(Files.readAllBytes(file)) : null;
			default:
				return objectMethod(proxy, method.getName(), args, method.getReturnType());
			}
		});
	}

	private static WebApp webApp(ServletContext ctx) {
		Configuration config = new Configuration();
		Map<String, Object> attributes = new HashMap<>();
		return proxy(WebApp.class, (proxy, method, args) -> {
			switch (method.getName()) {
			case "getServletContext":
				return ctx;
			case "getConfiguration":
				return config;
			case "getAttribute":
				return attributes.get(args[0]);
			case "setAttribute":
				return attributes.put((String) args[0], args[1]);
			default:
				return objectMethod(proxy, method.getName(), args, method.getReturnType());
			}
		});
	}

	private static Object objectMethod(Object proxy, String name, Object[] args, Class<?> returnType) {
		switch (name) {
		case "equals":
			return proxy == args[0];
		case "hashCode":
			return System.identityHashCode(proxy);
		case "toString":
			return "B110_ZK_6379Test proxy";
		default:
			return returnType.isPrimitive() && returnType != void.class ? Array.get(Array.newInstance(returnType, 1), 0) : null;
		}
	}

	private static <T> T proxy(Class<T> type, InvocationHandler handler) {
		return type.cast(Proxy.newProxyInstance(B110_ZK_6379Test.class.getClassLoader(), new Class<?>[] { type }, handler));
	}

	private static List<String> values(NodeInfo node) {
		List<String> values = new ArrayList<>();
		if (node == null) {
			values.add("<no page definition>");
			return values;
		}
		if (node instanceof ComponentInfo) {
			for (Property property : ((ComponentInfo) node).getProperties())
				if (!property.isNativeInfo())
					values.add(property.getRawValue());
		} else if (node instanceof TextInfo) {
			values.add(((TextInfo) node).getRawValue());
		}
		for (NodeInfo child : node.getChildren())
			values.addAll(values(child));
		return values;
	}

	private static String escape(String value) {
		StringBuilder sb = new StringBuilder();
		for (char c : value.toCharArray()) {
			if (c >= 0x20 && c < 0x7f && c != '\\')
				sb.append(c);
			else
				sb.append("\\u").append(Integer.toHexString(0x10000 | c).substring(1));
		}
		return sb.toString();
	}
}
