/* Templates.java

	Purpose:
		
	Description:
		
	History:
		Fri Oct  2 09:24:26 CST 2015, Created by chunfu

Copyright (C)  2015 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zk.ui;

import static org.zkoss.lang.Generics.cast;

import java.util.List;

import org.zkoss.zk.ui.sys.ComponentCtrl;
import org.zkoss.zk.ui.util.Template;

/**
 * Utilities to look up a {@link Template} by name, as a component does when
 * it renders its model with a template, such as {@code <template name="model">}.
 *
 * <p>The lookup starts from the given component ({@link Component#getTemplate})
 * and goes up through its ancestors and the shadow elements they host,
 * and finally checks the page ({@link Page#getTemplate}). The page is checked
 * only when the topmost ancestor is attached to a page; a detached component
 * whose lookup reaches that step causes {@link NullPointerException}.
 * @author chunfu
 * @since 8.0.0
 */
public class Templates {
	/** Looks up the template of the given name, starting from the given
	 * component. It is a shortcut of {@code lookup(comp, comp, name, null, false)}.
	 * @param comp the component to start the lookup from
	 * @param name the name of the template
	 * @return the template, or null if not found
	 */
	public static Template lookup(Component comp, String name) {
		return lookup(comp, comp, name);
	}

	/** A shortcut of {@code lookup(comp, base, name, null, false)}.
	 * @param comp the component to start the lookup from
	 * @param base the component the lookup is made for
	 * @param name the name of the template
	 * @return the template, or null if not found
	 * @see #lookup(Component, Component, String, Component, boolean)
	 */
	public static Template lookup(Component comp, Component base, String name) {
		return lookup(comp, base, name, null);
	}

	/** A shortcut of {@code lookup(comp, base, name, compBase, false)}.
	 * @param comp the component to start the lookup from
	 * @param base the component the lookup is made for
	 * @param name the name of the template
	 * @param compBase the component that gives precedence to the templates of
	 * the shadow element it is distributed into. Usually null.
	 * @return the template, or null if not found
	 * @see #lookup(Component, Component, String, Component, boolean)
	 */
	public static Template lookup(Component comp, Component base, String name, Component compBase) {
		return lookup(comp, base, name, compBase, false);
	}

	/**
	 * Looks up the template of the given name, with full control of the lookup.
	 * If you are not sure what the arguments mean, use
	 * {@link #lookup(Component, String)} instead.
	 *
	 * @param comp the component to start the lookup from. If null, null is returned.
	 * @param base the component the lookup is made for; usually the same as {@code comp}.
	 * @param name the name of the template. An empty name is looked up only
	 * in {@code comp}, not in its ancestors.
	 * @param compBase a component that, if it is a distributed child of a
	 * {@link ShadowElement}, makes the templates defined inside that shadow element
	 * take precedence. Usually null.
	 * @param excludeBase whether to skip the templates of {@code base}. Usually false.
	 * @return the template, or null if not found
	 */
	public static Template lookup(Component comp, Component base, String name, Component compBase,
			boolean excludeBase) {
		if (comp == null)
			return null;
		Template template = (excludeBase && comp == base) ? null : comp.getTemplate(name);
		if (template == null && !("".equals(name))) { // empty string cannot lookup recursively.
			if (comp instanceof ShadowElement) {
				Component shadowHost = ((ShadowElement) comp).getShadowHost();
				return lookup(shadowHost != null ? shadowHost : comp.getParent(), base, name, null, excludeBase);
			} else {
				if (comp instanceof ComponentCtrl) {
					ComponentCtrl cCtrl = (ComponentCtrl) comp;
					// Bug ZK-2855: shadowElement containing compBase have the highest search priority
					List<ShadowElement> list = cCtrl.getShadowRoots();
					if (!list.isEmpty()) {
						for (ShadowElement sh : list) {
							if (sh != base && sh instanceof HtmlShadowElement
									&& !(excludeBase && base.getClass().isInstance(sh))) {
								HtmlShadowElement shadow = (HtmlShadowElement) sh;
								Template tmp = shadow.getTemplate(name);
								if (tmp != null) {
									if (template == null) {
										// Bug ZK-2855: only assign first match, all following matches will be discarded
										template = tmp;
									}
									if (compBase != null) {
										switch (HtmlShadowElement.inRange(shadow, compBase)) {
										case FIRST:
										case IN_RANGE:
										case LAST:
											// Bug ZK-2855: only overwrite when compBase belongs to a shadow
											template = tmp;
											break;
										}
									}
								} else if (template == null) {
									switch (HtmlShadowElement.inRange(shadow, compBase)) {
									case IN_RANGE:
									case FIRST:
									case LAST:
										template = findShadowChildTemplate(shadow, compBase, name);
										break;
									}
								}
							}
						}
						if (template != null)
							return template;
					}
				}
				//ZK-2623: page scope template
				Component parent = comp.getParent();
				if (parent != null)
					return lookup(parent, base, name, comp, excludeBase);
				else
					template = comp.getPage().getTemplate(name);
			}
		}
		return template;
	}

	private static Template findShadowChildTemplate(HtmlShadowElement shadow, Component compBase, String name) {
		List<ShadowElement> children = cast(shadow.getChildren());
		if (!children.isEmpty()) {
			Template t;
			for (ShadowElement child : children) {
				if (child instanceof HtmlShadowElement) {
					HtmlShadowElement current = (HtmlShadowElement) child;
					switch (HtmlShadowElement.inRange(current, compBase)) {
					case IN_RANGE:
					case FIRST:
					case LAST:
						t = findShadowChildTemplate(current, compBase, name);
						if (t != null)
							return t;
						t = current.getTemplate(name);
						if (t != null)
							return t;
						break;
					}
				}
			}
		}
		return null;
	}
}
