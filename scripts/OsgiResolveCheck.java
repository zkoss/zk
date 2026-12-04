/* OsgiResolveCheck.java

		Purpose:

		Description:

		History:
				Mon Dec  7 13:05:21 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleException;
import org.osgi.framework.Constants;
import org.osgi.framework.launch.Framework;
import org.osgi.framework.launch.FrameworkFactory;
import org.osgi.framework.wiring.FrameworkWiring;

/**
 * Installs ZK CE bundles into Equinox and verifies runtime OSGi resolution without portlet-api,
 * TLD resource visibility and dynamic loading of commons-fileupload2. The jars after {@code --}
 * are dependencies: their resolution failures are only warnings.
 *
 * <p>Usage: {@code java -cp org.eclipse.osgi.jar scripts/OsgiResolveCheck.java <CE jar>... [-- <dependency jar>...]}
 */
public class OsgiResolveCheck {
	public static void main(String[] args) throws Exception {
		if (args.length == 0) {
			log("SEVERE", "Usage: java -cp org.eclipse.osgi.jar scripts/OsgiResolveCheck.java <CE jar>... [-- <dependency jar>...]");
			System.exit(1);
		}
		Path storage = Files.createTempDirectory("osgi-check");
		Framework fw = newFramework(storage);
		int failures = 0;
		try {
			fw.start();
			BundleContext ctx = fw.getBundleContext();
			Map<String, Bundle> bySymbolicName = new LinkedHashMap<>();
			Set<String> ceBundles = new HashSet<>();
			boolean dependency = false;
			for (String a : args) {
				if (a.equals("--")) {
					dependency = true;
					continue;
				}
				String name = Paths.get(a).getFileName().toString();
				try {
					Bundle b = ctx.installBundle(Paths.get(a).toUri().toString());
					String bsn = b.getSymbolicName();
					if (bsn == null) {
						log("SEVERE", "INSTALL FAILED  " + name + ": missing Bundle-SymbolicName");
						failures++;
						continue;
					}
					bySymbolicName.put(bsn, b);
					if (!dependency) {
						ceBundles.add(bsn);
					}
					log("INFO", "installed  " + name + " -> " + bsn + " " + b.getVersion());
				} catch (BundleException e) {
					log("SEVERE", "INSTALL FAILED  " + name + ": " + e.getMessage());
					failures++;
				}
			}
			Bundle probe = ctx.installBundle("probe", probeJar());
			fw.adapt(FrameworkWiring.class).resolveBundles(null);

			log("INFO", "[check 1] bundle resolution (without portlet-api)");
			for (Bundle b : bySymbolicName.values()) {
				String bsn = b.getSymbolicName();
				boolean ceBundle = ceBundles.contains(bsn);
				boolean fragment = b.getHeaders("").get(Constants.FRAGMENT_HOST) != null;
				if (b.getState() != Bundle.INSTALLED) {
					log("INFO", "  resolved   " + bsn);
					continue;
				}
				String msg;
				if (fragment) {
					msg = "  UNRESOLVED " + bsn + " (fragment; its host is not resolved)";
				} else {
					String reason = "";
					try {
						b.start();
					} catch (BundleException e) {
						reason = e.getMessage().replaceAll("\\s+", " ");
					}
					msg = "  UNRESOLVED " + bsn + ": " + reason;
				}
				if (ceBundle) {
					log("SEVERE", msg);
					failures++;
				} else {
					log("WARNING", msg);
				}
			}

			log("INFO", "[check 2] TLD resources visible to other bundles");
			for (String tld : List.of("web/WEB-INF/tld/zk/core.dsp.tld", "web/WEB-INF/tld/web/core.dsp.tld")) {
				boolean ok = probe.getResource(tld) != null;
				if (ok) {
					log("INFO", "  visible     " + tld);
				} else {
					log("SEVERE", "  NOT VISIBLE " + tld);
					failures++;
				}
			}

			log("INFO", "[check 3] zk bundle loads commons-fileupload2 javax class");
			Bundle zk = bySymbolicName.get("zk");
			if (zk != null && zk.getState() != Bundle.INSTALLED) {
				try {
					zk.loadClass("org.apache.commons.fileupload2.javax.JavaxServletFileUpload");
					log("INFO", "  loaded");
				} catch (ClassNotFoundException | LinkageError e) {
					log("SEVERE", "  NOT FOUND: " + e.getMessage());
					failures++;
				}
			} else {
				log("SEVERE", "  skipped: zk is not resolved");
				failures++;
			}
		} finally {
			stopQuietly(fw);
			deleteRecursively(storage);
		}
		if (failures == 0) {
			log("INFO", "RESULT: PASS");
		} else {
			log("SEVERE", "RESULT: FAIL (" + failures + ")");
		}
		System.exit(failures == 0 ? 0 : 1);
	}

	private static void log(String level, String msg) {
		System.out.println("[" + level + "] " + msg);
	}

	private static Framework newFramework(Path storage) {
		return ServiceLoader.load(FrameworkFactory.class).iterator().next().newFramework(Map.of(
				"org.osgi.framework.storage", storage.toString(),
				"org.osgi.framework.storage.clean", "onFirstInit"));
	}

	private static void stopQuietly(Framework fw) {
		try {
			fw.stop();
			fw.waitForStop(0);
		} catch (BundleException | InterruptedException e) {
			if (e instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
		}
	}

	private static void deleteRecursively(Path dir) {
		if (!Files.exists(dir)) {
			return;
		}
		try (var stream = Files.walk(dir)) {
			stream.sorted(Comparator.reverseOrder()).forEach(path -> {
				try {
					Files.deleteIfExists(path);
				} catch (IOException ignored) {
				}
			});
		} catch (IOException ignored) {
		}
	}

	private static InputStream probeJar() throws IOException {
		Manifest mf = new Manifest();
		Attributes at = mf.getMainAttributes();
		at.put(Attributes.Name.MANIFEST_VERSION, "1.0");
		at.putValue("Bundle-ManifestVersion", "2");
		at.putValue("Bundle-SymbolicName", "osgi.check.probe");
		at.putValue("DynamicImport-Package", "*");
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		new JarOutputStream(out, mf).close();
		return new ByteArrayInputStream(out.toByteArray());
	}
}
