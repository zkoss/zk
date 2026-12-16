/* JpaUtil.java

 {{IS_NOTE
 Purpose:
 
 Description:
 
 History:
 Mon Dec 17 2007, Created by jeffliu
 }}IS_NOTE

 Copyright (C) 2006 Potix Corporation. All Rights Reserved.

 {{IS_RIGHT
 }}IS_RIGHT
 */

package org.zkoss.zkplus.jpa;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.WebApps;

/**
 * Utilities to create and cache JPA {@link EntityManagerFactory} and
 * {@link EntityManager} objects in a ZK application.
 *
 * <p>An EntityManagerFactory is cached per persistence unit name in the web
 * application, and an EntityManager is cached per persistence unit name in
 * the current execution, so the same EntityManager is returned within one
 * execution; the methods that return or close an EntityManager must be
 * called in an execution. {@link OpenEntityManagerInViewListener} wraps each
 * top-level execution in a transaction of the default EntityManager and
 * closes it.
 *
 * <p>The methods that take no persistence unit name, or are given null or an
 * empty one, use the default persistence unit, specified by the preference
 * {@link #CONFIG} in {@code WEB-INF/zk.xml}:
 * <pre>{@code
 * <preference>
 *     <name>JpaUtil.PersistenceUnitName</name>
 *     <value>PERSISTENCE_UNIT_NAME</value>
 * </preference>
 * }</pre>
 * <p>If the default is needed and the preference is not specified, a
 * {@link UiException} is thrown. If a factory cannot be created, an
 * {@link ExceptionInInitializerError} is thrown.
 * <p>Applicable to EJB version 3.2.ga or later</p>
 * @author Jeff
 * @since 3.0.2
 */
public class JpaUtil {

	private static final Logger log = LoggerFactory.getLogger(JpaUtil.class);

	/** The name of the preference in {@code WEB-INF/zk.xml} that specifies
	 * the default persistence unit name.
	 */
	public static final String CONFIG = "JpaUtil.PersistenceUnitName";

	/** The name of the web application attribute holding the cached
	 * EntityManagerFactory objects, a map from persistence unit name to factory.
	 */
	public static final String JPA_EMF_MAP = "org.zkoss.zkplus.jpa.EmfMap";

	/** The name of the execution attribute holding the EntityManager objects
	 * of the current execution, a map from persistence unit name to manager.
	 */
	public static final String JPA_EM_MAP = "org.zkoss.zkplus.jpa.EmMap";

	@SuppressWarnings("unchecked")
	private static Map<String, EntityManagerFactory> getEmfMap() {
		WebApp webApp = WebApps.getCurrent();
		if (webApp != null) {
			Map map = (Map) webApp.getAttribute(JPA_EMF_MAP);
			if (map == null) {
				map = new HashMap();
				webApp.setAttribute(JPA_EMF_MAP, map);
			}
			return map;
		} else {
			throw new UiException("WebApp not found. Please check if zk.xml is configured correctly.");
		}
	}

	@SuppressWarnings("unchecked")
	private static Map<String, EntityManager> getEmMap() {
		Execution current = Executions.getCurrent();
		Map map = (Map) current.getAttribute(JPA_EM_MAP);
		if (map == null) {
			map = new HashMap();
			Executions.getCurrent().setAttribute(JPA_EM_MAP, map);
		}
		return map;
	}

	/**
	 * Returns the EntityManagerFactory of the default persistence unit,
	 * specified by the preference {@link #CONFIG} (see the class description),
	 * creating it if not created yet.
	 *
	 * @return the EntityManagerFactory.
	 */
	public static EntityManagerFactory getEntityManagerFactory() {
		return initEntityManagerFactory(null, null);
	}

	/**
	 * Returns the EntityManagerFactory of the specified persistence unit,
	 * creating it if not created yet.
	 *
	 * @param puName the persistence unit name; null or empty for the default one.
	 * @return the EntityManagerFactory.
	 */
	public static EntityManagerFactory getEntityManagerFactory(String puName) {
		return initEntityManagerFactory(puName, null);
	}

	/**
	 * Returns the EntityManagerFactory of the specified persistence unit,
	 * created with the given properties.
	 * <p>Unless {@code properties} is null, it always creates a new
	 * EntityManagerFactory and caches it in place of the previous one.
	 *
	 * @param puName the persistence unit name; null or empty for the default one.
	 * @param properties the properties to create the factory with, or null
	 * to behave like {@link #getEntityManagerFactory(String)}.
	 * @return the EntityManagerFactory.
	 */
	public static EntityManagerFactory getEntityManagerFactory(String puName, Map properties) {
		return initEntityManagerFactory(puName, properties);
	}

	/**
	 * Returns the EntityManager of the default persistence unit, specified by
	 * the preference {@link #CONFIG} (see the class description), for the
	 * current execution.
	 * The same EntityManager is returned within one execution; it is created
	 * the first time.
	 * @return the EntityManager.
	 */
	public static EntityManager getEntityManager() {
		return initEntityManger(null, null);
	}

	/**
	 * Returns the EntityManager of the specified persistence unit for the
	 * current execution, creating it the first time.
	 * If the EntityManagerFactory of that persistence unit is not created
	 * yet, it is created as well.
	 * <p>The EntityManager returned by this method is the same within one
	 * execution for the same persistence unit name.
	 *
	 * @param puName the persistence unit name; null or empty for the default one.
	 * @return the EntityManager.
	 */
	public static EntityManager getEntityManager(String puName) {
		return initEntityManger(puName, null);
	}

	/**
	 * Closes the EntityManager of the default persistence unit, specified by
	 * the preference {@link #CONFIG} (see the class description), for the
	 * current execution.
	 * It is the same as {@link #closeEntityManager(String) closeEntityManager(null)}.
	 * @since 3.0.7
	 */
	public static void closeEntityManager() {
		closeEntityManager(null);
	}

	/**
	 * Closes the EntityManager of the specified persistence unit for the
	 * current execution, and removes it from the execution, so the next
	 * {@link #getEntityManager(String)} creates a new one.
	 * It does nothing if there is no such EntityManager.
	 * @param puName the persistence unit name; null or empty for the default one.
	 * @since 3.0.7
	 */
	public static void closeEntityManager(String puName) {
		EntityManager em = getEmMap().remove(getPersistenceUnitName(puName));
		if (em != null && em.isOpen())
			em.close();
	}

	/**
	 * Returns an EntityManager of the specified persistence unit for the
	 * current execution, created with the given properties.
	 * <p>Unless {@code properties} is null, it always creates a new
	 * EntityManagerFactory and a new EntityManager, and caches both in place
	 * of the previous ones.
	 *
	 * @param puName the persistence unit name; null or empty for the default one.
	 * @param properties the properties to create the factory with, or null
	 * to behave like {@link #getEntityManager(String)}.
	 * @return the EntityManager.
	 */
	public static EntityManager getEntiyManager(String puName, Map properties) {
		return initEntityManger(puName, properties);
	}

	/*
	 * If EntityManagerFactory with persistence name puName is not found in Map,
	 * created a new one and return; or return a new created EntityManagerFactory
	 * directly.
	 */
	private static EntityManagerFactory initEntityManagerFactory(String puName, Map properties) {
		EntityManagerFactory emf;
		if (properties == null) {
			emf = getEmfMap().get(puName);
			if (emf == null) {
				emf = createEntityManagerFactory(puName, null);
				getEmfMap().put(puName, emf);
			}
		} else {
			emf = createEntityManagerFactory(puName, properties);
			getEmfMap().put(puName, emf);
		}
		return emf;
	}

	/*
	 * If EntityManager with persistence name puName is not found in Map,
	 * created a new one; or return the existing EntityManager of this execution directly.
	 */
	private static EntityManager initEntityManger(String puName, Map properties) {
		EntityManager em;
		if (properties == null) {
			String puName2 = getPersistenceUnitName(puName);
			em = getEmMap().get(puName2);
			if (em == null) {
				em = createEntityManager(puName, null);
				getEmMap().put(puName2, em);
			}
		} else {
			em = createEntityManager(puName, properties);
			getEmMap().put(getPersistenceUnitName(puName), em);
		}
		return em;
	}

	/*
	 * Create the EntityManagerFactory by persistence unit name. If persistence
	 * unit name not given, using the one which is defined in zk.xml
	 */
	private static EntityManagerFactory createEntityManagerFactory(String puName, Map properties) {
		puName = getPersistenceUnitName(puName);
		EntityManagerFactory emf;
		try {
			if (properties == null) {
				emf = Persistence.createEntityManagerFactory(puName);
				log.info("EntityManagerFactory for: " + puName + " is created ");
			} else {
				emf = Persistence.createEntityManagerFactory(puName, properties);
				log.info("EntityManagerFactory for: " + puName + " with properties " + properties + " is created ");
			}
		} catch (Exception ex) {
			log.error("Initial EntityManagerFactory creation failed." + ex);
			throw new ExceptionInInitializerError(ex);
		}
		getEmfMap().put(puName, emf);
		return emf;
	}

	/*
	 * Create the EntityManager by persistence unit name. If persistence unit
	 * name not given, using the one which is defined in zk.xml
	 */
	private static EntityManager createEntityManager(String puName, Map properties) {
		puName = getPersistenceUnitName(puName);
		EntityManager em = initEntityManagerFactory(puName, properties).createEntityManager();
		return em;
	}

	private static String getPersistenceUnitName(String pu) {
		if (pu == null || pu.isEmpty()) {
			var webApp = WebApps.getCurrent();
			if (webApp != null) {
				final org.zkoss.zk.ui.util.Configuration config = webApp.getConfiguration();
				pu = config.getPreference(CONFIG, null);
			}
		}
		if (pu == null) {
			throw new UiException("Forget to specify the preference of " + CONFIG + " in WEB-INF/zk.xml?");
		}
		return pu;
	}
}
