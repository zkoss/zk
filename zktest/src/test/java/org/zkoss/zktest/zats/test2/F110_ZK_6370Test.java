/* F110_ZK_6370Test.java

	Purpose:

	Description:

	History:
		Fri Dec 25 17:22:48 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import org.zkoss.bind.xel.zel.TreeModelELResolver;
import org.zkoss.zhtml.Input;
import org.zkoss.zul.DefaultTreeModel;
import org.zkoss.zul.DefaultTreeNode;

public class F110_ZK_6370Test {
	@Test
	@SuppressWarnings("removal") // new Boolean(true) is a true Boolean that is not Boolean.TRUE
	public void inputReadonlyAcceptsAnyTrueBoolean() {
		Input input = new Input();
		input.setReadonly(new Boolean(true));
		assertTrue(input.isReadonly());
	}

	@Test
	public void treeModelCommonPropertyTypeIsIntArray() {
		DefaultTreeModel<Object> model = new DefaultTreeModel<>(new DefaultTreeNode<>(null, new ArrayList<>()));
		assertEquals(int[].class, new TreeModelELResolver().getCommonPropertyType(null, model));
	}
}
