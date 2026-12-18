/* TreeitemRenderer.java

	Purpose:
		
	Description:
		
	History:
		Aug 10 2007, Created by Jeff Liu

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zul.event.TreeDataEvent;

/**
 * Renders a node of a {@link TreeModel} into a {@link Treeitem} of a
 * {@link Tree}.
 *
 * <p>Assign a renderer with {@link Tree#setItemRenderer(TreeitemRenderer)}.
 * Without one, the tree uses its {@code model} template or, if there is no
 * template, a {@link Treerow} with one {@link Treecell} showing
 * the data converted by {@link org.zkoss.lang.Objects#toString(Object)}.
 * When the tree has a model, assigning another
 * renderer renders the whole tree again in a later event, and a
 * {@code CONTENTS_CHANGED}, {@code INTERVAL_ADDED} or
 * {@code STRUCTURE_CHANGED} {@link TreeDataEvent} fired by the model makes
 * the tree render the affected items again.
 *
 * <pre>{@code
 * tree.setItemRenderer((Treeitem item, DefaultTreeNode<Person> node, int index) -> {
 *     Person person = node.getData();
 *     Treerow row = new Treerow();
 *     row.appendChild(new Treecell(person.getName()));
 *     row.appendChild(new Treecell(String.valueOf(person.getAge())));
 *     item.appendChild(row);
 *     item.setValue(person);
 * });
 * }</pre>
 *
 * <p>To be notified before and after a batch of items is rendered (for
 * example, to use one transaction for the whole batch), implement
 * {@link RendererCtrl} too.
 *
 * @author Jeff Liu
 * @since 3.0.0
 * @see TreeModel
 * @see Tree
 */
public interface TreeitemRenderer<T> {
	/**
	 * Renders the data to the specified tree item.
	 *
	 * <p>The item is already attached to the tree and has no {@link Treerow}.
	 * It has no child at all, except when the tree renders it because of a
	 * {@link TreeDataEvent}: then the item of a non-leaf node may already hold
	 * its {@link Treechildren}.
	 *
	 * <ul>
	 * <li>Only a {@link Treerow} and a {@link Treechildren} can be children of
	 * the item, at most one of each; anything else throws a
	 * {@link org.zkoss.zk.ui.UiException}.</li>
	 * <li>Append a new {@link Treerow} that shows the data, or call
	 * {@link Treeitem#setLabel}, which creates the treerow.</li>
	 * <li>Do not append a {@link Treechildren}: the tree adds one for a
	 * non-leaf node itself.</li>
	 * </ul>
	 *
	 * @param item the tree item to render the data into
	 * @param data the node, as returned by {@link TreeModel#getChild(Object, int)}
	 * @param index the index of the node among its siblings, that is, the
	 * children of the same parent node
	 * @throws Exception if the data cannot be rendered. The tree sets the
	 * item's label to the exception message and passes the exception to
	 * {@link RendererCtrl#doCatch} if this renderer implements
	 * {@link RendererCtrl}; otherwise it rethrows it wrapped in a
	 * {@link org.zkoss.zk.ui.UiException}.
	 */
	public void render(Treeitem item, T data, int index) throws Exception;
}
