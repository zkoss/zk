/* F110_ZK_6110_ValidationTest.java

        Purpose:
                
        Description:
                
        History:
                Thu Jul 23 14:50:33 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.Listbox;
import org.zkoss.zul.Listheader;

public class F110_ZK_6110_ValidationTest {
	@Test
	public void setResponsive_rejectsUpperCase() {
		assertThrows(WrongValueException.class, () -> new Listbox().setResponsive("STACKING"));
	}

	@Test
	public void setResponsive_rejectsTableLiteral() {
		assertThrows(WrongValueException.class, () -> new Listbox().setResponsive("table"));
	}

	@Test
	public void setResponsive_rejectsRandomString() {
		assertThrows(WrongValueException.class, () -> new Listbox().setResponsive("flex"));
	}

	@Test
	public void setResponsive_acceptsStacking() {
		Listbox lb = new Listbox();
		lb.setResponsive("stacking");
		assertEquals("stacking", lb.getResponsive());
	}

	@Test
	public void setResponsive_acceptsNone() {
		Listbox lb = new Listbox();
		lb.setResponsive("none");
		assertEquals("none", lb.getResponsive());
	}

	@Test
	public void setResponsive_emptyNormalizesToNull() {
		Listbox lb = new Listbox();
		lb.setResponsive("stacking");
		lb.setResponsive("");
		assertNull(lb.getResponsive(), "empty string should normalize to null");
	}

	@Test
	public void setResponsive_defaultIsNull() {
		assertNull(new Listbox().getResponsive());
	}

	@Test
	public void setResponsiveColumns_storedVerbatim() {
		Listbox lb = new Listbox();
		lb.setResponsiveColumns("sm-2 md-none lg-3");
		assertEquals("sm-2 md-none lg-3", lb.getResponsiveColumns());
	}

	@Test
	public void setResponsiveColumns_acceptsAnyStringNoServerException() {
		// Server does NOT parse — invalid tokens are dropped on the client.
		Listbox lb = new Listbox();
		lb.setResponsiveColumns("garbage tokens here");
		assertEquals("garbage tokens here", lb.getResponsiveColumns());
	}

	@Test
	public void setResponsiveColumns_emptyNormalizesToNull() {
		Listbox lb = new Listbox();
		lb.setResponsiveColumns("sm-1");
		lb.setResponsiveColumns("");
		assertNull(lb.getResponsiveColumns());
	}

	@Test
	public void setResponsiveColumns_defaultIsNull() {
		assertNull(new Listbox().getResponsiveColumns());
	}

	@Test
	public void listheader_responsiveVisibleDefaultsTrue() {
		assertTrue(new Listheader().isResponsiveVisible());
	}

	@Test
	public void listheader_setResponsiveVisibleFalse() {
		Listheader h = new Listheader();
		h.setResponsiveVisible(false);
		assertTrue(!h.isResponsiveVisible());
	}
}
