/* Path.java

	Purpose:
		
	Description:
		
	History:
		Thu Jan 19 14:07:44     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import org.zkoss.io.Files;
import org.zkoss.zk.ui.sys.ExecutionCtrl;

/**
 * A path that identifies a component by the IDs of its ID space owners
 * ({@link IdSpace}).
 * <p>There are three formats:
 * <ul>
 * <li>{@code //page-id/comp-id/comp-id}: starting from the page of the given ID</li>
 * <li>{@code /comp-id/comp-id}: starting from the current page</li>
 * <li>{@code comp-id/comp-id}: relative to a given ID space</li>
 * </ul>
 * Each ID except the last must be the ID of an ID space owner, and {@code ..}
 * means the parent ID space.
 * For example, {@code Path.getComponent("/win/ok")} returns the fellow
 * {@code ok} in the ID space of the window {@code win} of the current page.
 *
 * <p>Alternatively, you can use {@link Component#query}
 * or {@link Component#queryAll}.
 *
 * @author tomyeh
 */
public class Path {
	private final String _path;

	/** Constructs an empty path. */
	public Path() {
		this((String) null);
	}

	/** Constructs a path.
	 * @param path the path, which is normalized
	 */
	public Path(String path) {
		_path = Files.normalize(path);
	}

	/** Constructs a path by joining a parent path and a child path with "/".
	 * @param parent the parent path; ignored if null or empty
	 * @param child the child path; ignored if null or empty
	 */
	public Path(String parent, String child) {
		this(parent == null || parent.length() == 0 ? child
				: child == null || child.length() == 0 ? parent : parent + '/' + child);
	}

	/** Constructs a path by joining a parent path and a child path with "/".
	 * @param parent the parent path; ignored if null
	 * @param child the child path; ignored if null or empty
	 */
	public Path(Path parent, String child) {
		this(parent != null ? parent.getPath() : null, child);
	}

	/** Constructs the path of the specified component.
	 * @param comp the component whose path is taken
	 * @see #getPath(Component)
	 */
	public Path(Component comp) {
		this(getPath(comp));
	}

	/** Returns the path, normalized.
	 * @return the normalized path; an empty string if constructed with null
	 */
	public String getPath() {
		return _path;
	}

	/** Returns the absolute path of the specified component, such as
	 * {@code /win/ok}, made of the IDs of its ID space owners up to the page.
	 * <p>The component must be attached to a page, or its topmost ancestor must be
	 * an ID space owner (e.g., a detached {@code Window}); otherwise,
	 * {@link ClassCastException} is thrown.
	 * @param comp the component whose path is returned
	 * @return the absolute path, such as {@code /win/ok}
	 * @exception UiException if the component or one of its ID space owners
	 * has no ID
	 */
	public static final String getPath(Component comp) {
		final StringBuffer sb = new StringBuffer(64);
		for (;;) {
			if (sb.length() > 0)
				sb.insert(0, '/');
			final String compId = comp.getId();
			if (compId.length() == 0)
				throw new UiException("ID required: " + comp);
			sb.insert(0, compId);
			IdSpace is = comp.getSpaceOwner();
			if (is instanceof Page)
				break;

			if (is == comp) {
				final Component p = ((Component) is).getParent();
				if (p == null)
					break;
				is = p.getSpaceOwner();
				if (is instanceof Page)
					break;
			}
			comp = (Component) is;
		}
		sb.insert(0, '/');
		return sb.toString();
	}

	/** Returns the component with this path, or null if no such component.
	 * @return the component, or null if not found
	 */
	public Component getComponent() {
		return getComponent0(null, _path);
	}

	/** Returns the component of the specified path, or null if no such component.
	 * A relative path is not supported here; use
	 * {@link #getComponent(IdSpace, String)} instead.
	 * @param path the path, which is normalized
	 * @return the component, or null if not found
	 */
	public static final Component getComponent(String path) {
		return getComponent0(null, Files.normalize(path));
	}

	/** Returns the component of the specified path which is related
	 * to the specified ID space, or null if no such component.
	 *
	 * @param is the current ID space. It is required only if the path is relative
	 * (in other words, not starting with / or //).
	 * @param path the path, which is normalized
	 * @return the component, or null if not found
	 */
	public static final Component getComponent(IdSpace is, String path) {
		return getComponent0(is, Files.normalize(path));
	}

	private static final Component getComponent0(IdSpace is, String path) {
		Component found = null;
		for (int j = 0, k;; j = k + 1) {
			k = path.indexOf('/', j);

			if (k == 0) {
				final Execution exec = Executions.getCurrent();
				final Desktop desktop = exec.getDesktop();
				Page page = ((ExecutionCtrl) exec).getCurrentPage();
				if (page == null) {
					page = desktop.getFirstPage();
					if (page == null)
						return null;
				}

				if (path.length() == 1)
					return page.getFirstRoot(); //the first root assumed

				if (path.charAt(1) == '/') {
					k = path.indexOf('/', 2);
					if (k < 0)
						return null; //page is not component

					final String nm = path.substring(2, k);
					is = desktop.getPageIfAny(nm);
					if (is == null)
						return null;
				} else {
					is = page;
				}
				continue;
			}

			final String nm = k >= 0 ? path.substring(j, k) : path.substring(j);
			if ("..".equals(nm)) {
				if (!(is instanceof Component))
					return null;

				final Component c = (Component) is;
				final Component p = c.getParent();
				is = p != null ? p.getSpaceOwner() : c.getPage();
				if (k < 0) {
					return (is instanceof Component) ? (Component) is : null;
				}
				continue;
			}
			if (is == null)
				return null;

			final Component c = is.getFellowIfAny(nm);
			if (k < 0 || c == null)
				return c;

			if (!(c instanceof IdSpace))
				return null;
			is = (IdSpace) c;
		}
	}

	public boolean equals(Object o) {
		if (this == o)
			return true;
		return o instanceof Path && ((Path) o)._path.equals(_path);
	}

	public int hashCode() {
		return _path.hashCode();
	}

	public String toString() {
		return _path;
	}
}
