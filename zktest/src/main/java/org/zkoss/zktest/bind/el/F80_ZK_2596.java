package org.zkoss.zktest.bind.el;

import java.math.BigDecimal;

import org.zkoss.bind.annotation.BindingParam;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zel.ELProcessor;

public class F80_ZK_2596 {
	public static String staticMethod() {
		return "staticMethod";
	}
	public static String staticField = "staticField";
	
	private String value;
	
	public F80_ZK_2596() {
		value = "value";
	}
	
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	
	@Command @NotifyChange("value")
	public void click(@BindingParam("key")String key) {
		value = key;
	}

	public static void main(String[] args) {
		ELProcessor elProc = new ELProcessor();
		
		System.out.println(elProc.eval("[1, 2, 3, 4, 5].stream().sum()"));
		
		String expression = "bar += 'hi' += foo";
		String ret1 = (String) elProc.getValue(expression, String.class);
	}
}
