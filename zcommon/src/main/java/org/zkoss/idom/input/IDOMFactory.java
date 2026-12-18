/* IDOMFactory.java


	Purpose:
	Description:
	History:
	2001/10/25 11:32:45, Create, Tom M. Yeh.

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.idom.input;

import org.zkoss.idom.Attribute;
import org.zkoss.idom.CData;
import org.zkoss.idom.Comment;
import org.zkoss.idom.DocType;
import org.zkoss.idom.Document;
import org.zkoss.idom.Element;
import org.zkoss.idom.EntityReference;
import org.zkoss.idom.Namespace;
import org.zkoss.idom.ProcessingInstruction;
import org.zkoss.idom.Text;

/**
 * A DOM factory. It is the interface used by {@link SAXBuilder} (through
 * {@link SAXHandler}) to create corresponding vertices. By implementing
 * this interface or extending {@link DefaultIDOMFactory}, caller could
 * create a set of vertices other than the default ones.
 *
 * @author tomyeh
 * @see SAXBuilder
 */
public interface IDOMFactory {
	/**
	 * Creates an Attribute without namespace.
	 *
	 * @param lname the local name
	 * @param value the value
	 * @return the new attribute
	 */
	public Attribute newAttribute(String lname, String value);
	/**
	 * Creates an Attribute with namespace.
	 *
	 * @param ns the namespace
	 * @param lname the local name
	 * @param value the value
	 * @return the new attribute
	 */
	public Attribute newAttribute(Namespace ns, String lname, String value);
	/**
	 * Creates a CData.
	 *
	 * @param text the text
	 * @return the new CDATA section
	 */
	public CData newCData(String text);
	/**
	 * Creates a Comment.
	 *
	 * @param text the text of the comment
	 * @return the new comment
	 */
	public Comment newComment(String text);
	/**
	 * Creates a DocType.
	 *
	 * @param elementName the root element's name
	 * @param publicId the public Id; null for empty
	 * @param systemId the system Id; null for empty
	 * @return the new document type
	 */
	public DocType newDocType(String elementName, String publicId, String systemId);
	/**
	 * Creates a Document.
	 *
	 * @param rootElement the root element; null for not available
	 * @param docType the document type; null for not available
	 * @return the new document
	 */
	public Document newDocument(Element rootElement, DocType docType);
	/**
	 * Creates an Element with a namespace.
	 *
	 * @param ns the namespace
	 * @param lname the local name
	 * @return the new element
	 */
	public Element newElement(Namespace ns, String lname);
	/**
	 * Creates an Element without namespace.
	 *
	 * @param lname the local name
	 * @return the new element
	 */
	public Element newElement(String lname);
	/**
	 * Creates a processing instruction.
	 *
	 * @param target the target
	 * @param data the raw data; null for empty
	 * @return the new processing instruction
	 */
	public ProcessingInstruction
	newProcessingInstruction(String target, String data);
	/**
	 * Creates an EntityReference.
	 *
	 * @param name the entity reference's name
	 * @return the new entity reference
	 */
	public EntityReference newEntityRef(String name);
	/**
	 * Creates a Text.
	 *
	 * @param text the text
	 * @return the new text
	 */
	public Text newText(String text);
}
