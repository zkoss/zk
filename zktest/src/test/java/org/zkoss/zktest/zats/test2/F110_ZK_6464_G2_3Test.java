/* F110_ZK_6464_G2_3Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:40:29 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G2_3Test extends WebDriverTestCase {
	// Captured before the parsing and formatting code was moved; one line per box.
	private static final String EXPECTED = """
			db ["undefined",{"error":"You must specify a number, rather than abc."},{"error":"You must specify a number, rather than -."},0.5,100,0.12,1234.5,0,{"error":"Illegal value"},1.2345678901234568e+24,1.25,125,1,10,1.25]
			dbF ["undefined",{"error":"You must specify a number, rather than abc."},{"error":"You must specify a number, rather than -."},0.5,100,0.12,1234.5,0,{"error":"Illegal value"},1.2345678901234568e+24,1.25,125,1,10,1.25]
			dbR ["undefined",{"error":"You must specify a number, rather than abc."},{"error":"You must specify a number, rather than -."},0.5,100,0.12,1234.5,0,{"error":"Illegal value"},1.2345678901234568e+24,{"server":true},125,1,10,{"server":true}]
			dsp [["undefined","undefined"],[{"error":"You must specify a number, rather than abc."},"undefined"],[{"error":"You must specify a number, rather than -."},"undefined"],[0.5,1],[100,0],[0.12,2],[1234.5,1],[0,0],[{"error":"Illegal value"},0],[1.2345678901234568e+24,20],[1.25,2],[125,0],[1,0],[10,0],[1.25,2]]
			dspF [["undefined","undefined"],[{"error":"You must specify a number, rather than abc."},"undefined"],[{"error":"You must specify a number, rather than -."},"undefined"],[0.5,1],[100,0],[0.12,2],[1234.5,1],[0,0],[{"error":"Illegal value"},0],[1.2345678901234568e+24,20],[1.25,2],[125,0],[1,0],[10,0],[1.25,2]]
			lb ["0","-1","9223372036854775807"]
			lbF ["0","-1","9,223,372,036,854,775,807"]
			dc ["0","-1.5","1234567890123456789012345.5"]
			dcF ["0","-1.5","1,234,567,890,123,456,789,012,345.5"]
			lb ["1.50","",""]
			lbF ["1.50","",""]
			dc ["1.50","",""]
			dcF ["1.50","",""]
			dbDe ["undefined",{"error":"You must specify a number, rather than abc."},{"error":"You must specify a number, rather than -."},5,100,0.12,1.2345,0,{"error":"Illegal value"},1.2345678901234568e+24,125,1.25,10,1,12.5]
			dbFDe ["undefined",{"error":"You must specify a number, rather than abc."},{"error":"You must specify a number, rather than -."},5,100,0.12,1.2345,0,{"error":"Illegal value"},1.2345678901234568e+24,125,1.25,10,1,12.5]
			dbRDe ["undefined",{"error":"You must specify a number, rather than abc."},{"error":"You must specify a number, rather than -."},5,100,0.12,1.2345,0,{"error":"Illegal value"},1.2345678901234568e+24,{"server":true},1.25,10,1,{"server":true}]
			dspDe [["undefined","undefined"],[{"error":"You must specify a number, rather than abc."},"undefined"],[{"error":"You must specify a number, rather than -."},"undefined"],[5,0],[100,0],[0.12,0],[1.2345,0],[0,0],[{"error":"Illegal value"},0],[1.2345678901234568e+24,0],[125,0],[1.25,0],[10,0],[1,0],[12.5,0]]
			dspFDe [["undefined","undefined"],[{"error":"You must specify a number, rather than abc."},"undefined"],[{"error":"You must specify a number, rather than -."},"undefined"],[5,0],[100,0],[0.12,0],[1.2345,0],[0,0],[{"error":"Illegal value"},0],[1.2345678901234568e+24,0],[125,0],[1.25,0],[10,0],[1,0],[12.5,0]]
			lbDe ["0","-1","9.223.372.036.854.775.807"]
			lbFDe ["0","-1","9.223.372.036.854.775.807"]
			dcDe ["0","-1,5","1.234.567.890.123.456.789.012.345,5"]
			dcFDe ["0","-1,5","1.234.567.890.123.456.789.012.345,5"]
			lbDe ["1.50","",""]
			lbFDe ["1.50","",""]
			dcDe ["1.50","",""]
			dcFDe ["1.50","",""]\
			""";

	@Test
	public void test() {
		connect();
		waitResponse();
		String record = getEval("function () {"
				+ " var texts = ['', 'abc', '-', '.5', '1e2', '12%', '1,234.5', '-0', '12345678901234567', '1234567890123456789012345', '1.25', '1,25', '1.0', '1,0', '12.5e-1'],"
				+ "  longs = ['0', '-1', '9223372036854775807'], decimals = ['0', '-1.5', '1234567890123456789012345.5'], out = [];"
				+ " function json(v) {"
				+ "  return JSON.stringify(v, function (k, x) { return Object.is(x, -0) ? '-0' : x === undefined ? 'undefined' : x; });"
				+ " }"
				+ " function record(id, values, call) {"
				+ "  var w = zk.Widget.$('$' + id);"
				+ "  out.push(id + ' ' + json(values.map(function (v) { return call(w, v); })));"
				+ " }"
				+ " ['', 'De'].forEach(function (de) {"
				+ "  ['db', 'dbF', 'dbR'].forEach(function (id) {"
				+ "   record(id + de, texts, function (w, v) { return w.coerceFromString_(v); });"
				+ "  });"
				+ "  ['dsp', 'dspF'].forEach(function (id) {"
				+ "   record(id + de, texts, function (w, v) { return [w.coerceFromString_(v), w._fixedDigits]; });"
				+ "  });"
				+ "  ['lb', 'lbF'].forEach(function (id) {"
				+ "   record(id + de, longs, function (w, v) { return w.coerceToString_(new zk.Long(v)); });"
				+ "  });"
				+ "  ['dc', 'dcF'].forEach(function (id) {"
				+ "   record(id + de, decimals, function (w, v) { return w.coerceToString_(new zk.BigDecimal(v)); });"
				+ "  });"
				+ "  ['lb', 'lbF', 'dc', 'dcF'].forEach(function (id) {"
				+ "   record(id + de, ['1.50', null, undefined], function (w, v) { return w.coerceToString_(v); });"
				+ "  });"
				+ " });"
				+ " return out.join('\\n');"
				+ "}()");
		assertEquals(EXPECTED, record);
	}
}
