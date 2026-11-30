package org.zkoss.zktest.bind.issue;

import org.zkoss.zul.Listitem;

public class B02224DebugListitem extends Listitem {
	private static final long serialVersionUID = 1L;

	static int count = 0;
	static long lastTime = System.currentTimeMillis();

	public B02224DebugListitem() {
		super();
		logCount();
	}

	public <T> B02224DebugListitem(String label, T value) {
		super(label, value);
		logCount();
	}

	public B02224DebugListitem(String label) {
		super(label);
		logCount();
	}

	private void logCount() {
		count++;
	}

	

}