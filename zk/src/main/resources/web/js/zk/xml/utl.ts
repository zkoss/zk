/* utl.ts

	Purpose:
		
	Description:
		
	History:
		Fri Nov 27 12:29:52     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

*/
/**
 * @class zk.xml.Utl
 * Utilities for parsing XML and others.
 * Refer to {@link zUtl} for basic utilities.
 */
export var Utl = {
	/**
	 * Loads XML from the resource at the specified URL.
	 * If the callback method is specified, the URL is loaded asynchronously and
	 * the callback is called with the XML document after the document is loaded and parsed.
	 * Otherwise the URL is loaded synchronously.
	 * It calls `load()` on the document, so it fails where the browser does not
	 * provide that method.
	 * @param url - the URL of the XML resource
	 * @param callback - the function called with the loaded document. It is typed
	 * as required, but the code accepts a falsy value to load synchronously
	 * @returns the document that is (being) loaded
	 */
	loadXML(url: string, callback: CallableFunction): DOMImplementation | XMLDocument {
		const doc: XMLDocument & Partial<{load(url: string); async: boolean}> = document.implementation.createDocument('', '', undefined);
		if (callback)
			doc.onload = function () {callback(doc);};
		if (!callback) doc.async = false;
		doc.load!(url);
		return doc;
	},
	/**
	 * Parses and returns the XML document from the specified text.
	 * @param text - the XML text
	 * @returns the parsed document
	 */
	parseXML(text: string): XMLDocument {
		if (typeof DOMParser != 'undefined')
			return (new DOMParser()).parseFromString(text, 'text/xml');
			//FF, Safar, Opera
	
		interface Doc extends XMLDocument {
			async: boolean;
			loadXML(text: string): void;
		}
		var doc = new ActiveXObject('Microsoft.XMLDOM') as Doc;
		doc.async = false;
		doc.loadXML(text);
		return doc;
	},
	/**
	 * Renames the type embedded in an URL.
	 * It assumes the type is embedded after the last dash (-) of the file name,
	 * and keeps the extension and a `;`-suffix (such as `;jsessionid=...`).
	 * A non-empty `type` replaces the part after the last dash of the file name, or
	 * is appended before the extension if the name has no dash. An empty `type`
	 * removes the dash and the type if there is a dash; otherwise the URL is unchanged.
	 *
	 * @example
	 * Renaming the type
	 * ```ts
	 * zk.xml.Utl.renType("/zkdemo/img/whatever-off.gif", "on");
	 * //return "/zkdemo/img/whatever-on.gif"
	 * ```
	 * @param url - the URL to modify
	 * @param type - the type to replace with
	 * @returns the new URL after replacing the type
	 */
	renType(url: string, type: string): string {
		var j = url.lastIndexOf(';'),
			suffix;
		if (j >= 0) {
			suffix = url.substring(j);
			url = url.substring(0, j);
		} else
			suffix = '';

		j = url.lastIndexOf('.');
		if (j < 0) j = url.length;
		var	k = url.lastIndexOf('-'),
			m = url.lastIndexOf('/'),
			ext = j <= m ? '' : url.substring(j),
			pref = k <= m ? j <= m ? url : url.substring(0, j) : url.substring(0, k);
		if (type) type = '-' + type;
		else type = '';
		return pref + type + ext + suffix;
	},

	/**
	 * Returns the text of the element: the `data` of its child text and CDATA
	 * nodes, concatenated. The text inside its child elements is not included.
	 * @param el - the DOM element.
	 * @returns the concatenated text
	 */
	getElementValue(el: HTMLElement): string {
		var txt = '';
		// eslint-disable-next-line zk/noNull
		for (let target: ChildNode | null = el.firstChild; target; target = target.nextSibling)
			if (target.nodeType == 3 || target.nodeType == 4) // a text or a CDATA node, not a comment
				txt += (target as CharacterData).data;
		return txt;
	}
};
zk.xml.Utl = Utl;