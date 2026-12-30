/* B110_ZK_6458Test.java

		Purpose:
				
		Description:
				
		History:
				Thu Dec 31 10:08:34 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6458Test extends WebDriverTestCase {
	@Test
	public void barcodescannerBundlesZXingOnce() {
		connect();
		waitResponse();
		loadBarcodescanner();
		assertEquals(1, occurrences("zkmax.barscanner.wpd", "No MultiFormat Readers were able to detect the code"));
	}

	// POSSIBLE_FORMATS (2) and the BarcodeFormat values are ZXing's enum ordinals
	@Test
	public void barcodeTypesGiveTheSameHints() {
		connect();
		waitResponse();
		loadBarcodescanner();
		assertEquals("QR=2:11;CODE128=2:4;EAN=2:7;EAN8=2:6;CODE39=2:2;CODE39VIN=2:2;"
				+ "CODABAR=2:1;UPC=2:14;UPC_E=2:15;I2OF5=2:8;PDF417=2:10;",
				getEval("(function () {"
						+ "var out = '';"
						+ "['QR', 'CODE128', 'EAN', 'EAN8', 'CODE39', 'CODE39VIN', 'CODABAR', 'UPC', 'UPC_E', 'I2OF5', 'PDF417']"
						+ ".forEach(function (type) {"
						+ "  zkmax.barscanner.Barcodescanner._zxingSetType({_types: [type]}, {reader: {setHints: function (hints) {"
						+ "    hints.forEach(function (formats, key) { out += type + '=' + key + ':' + formats.join(',') + ';'; });"
						+ "  }}});"
						+ "});"
						+ "return out;})()"));
	}

	@Test
	public void decodedFormatIsReportedForItsType() {
		connect();
		waitResponse();
		loadBarcodescanner();
		eval("(function () {"
				+ "window.detected = 'none';"
				+ "zkmax.barscanner.Barcodescanner._zxingDecode("
				+ "  {$n: function () {}, _types: ['QR', 'CODE128'], _doDetect: function (type, text) { window.detected = type + ':' + text; }},"
				+ "  {enable: true, decodeOnce: function () { return Promise.resolve({"
				+ "    getBarcodeFormat: function () { return 4; }, getText: function () { return 'abc'; }}); }});"
				+ "})()");
		assertEquals("CODE128:abc", getEval("window.detected"));
	}

	// loads the package only: a Barcodescanner widget would ask for the camera
	private void loadBarcodescanner() {
		eval("zk.load('zkmax.barscanner', function () { window.zk6458Loaded = true; })");
		new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(d -> "true".equals(getEval("window.zk6458Loaded === true")));
	}

	// the text of the package as the page loaded it
	private int occurrences(String wpd, String text) {
		return Integer.parseInt(getEval("(function () {"
				+ "var url = performance.getEntriesByType('resource').map(function (e) { return e.name.split(/[?;]/)[0]; })"
				+ "  .filter(function (name) { return name.endsWith('/" + wpd + "'); })[0],"
				+ "  xhr = new XMLHttpRequest();"
				+ "xhr.open('GET', url, false);"
				+ "xhr.send();"
				+ "return xhr.status == 200 ? xhr.responseText.split('" + text + "').length - 1 : -xhr.status;})()"));
	}
}
