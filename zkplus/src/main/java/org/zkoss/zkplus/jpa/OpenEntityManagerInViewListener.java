/* OpenEntityManagerInViewListener.java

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

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.util.ExecutionCleanup;
import org.zkoss.zk.ui.util.ExecutionInit;

/**
 * An execution listener that wraps each top-level execution in a transaction
 * of the JPA EntityManager returned by {@link JpaUtil#getEntityManager()},
 * the "Open EntityManager in View" pattern.
 *
 * <p>When an execution starts, it begins a transaction. When the execution
 * ends, it commits the transaction if no error occurred, or otherwise calls
 * {@link #handleException}, which by default rolls it back; then it closes the
 * EntityManager. Nested executions are ignored.
 *
 * <p>The EntityManager belongs to the default persistence unit, so the
 * preference {@link JpaUtil#CONFIG} must be specified as well. In
 * {@code WEB-INF/zk.xml}, add the following lines:
 * <pre>{@code
 * <listener>
 *     <listener-class>org.zkoss.zkplus.jpa.OpenEntityManagerInViewListener</listener-class>
 * </listener>
 * <preference>
 *     <name>JpaUtil.PersistenceUnitName</name>
 *     <value>PERSISTENCE_UNIT_NAME</value>
 * </preference>
 * }</pre>
 * <p>Applicable to EJB version 3.2.ga or later</p>
 * @author Jeff
 * @since 3.0.2
 */
public class OpenEntityManagerInViewListener implements ExecutionCleanup, ExecutionInit {
	private static final Logger log = LoggerFactory.getLogger(OpenEntityManagerInViewListener.class);

	public void cleanup(Execution exec, Execution parent, List errs) throws Exception {
		if (parent == null) {
			try {
				if (errs == null || errs.isEmpty()) {
					if (log.isDebugEnabled()) {
						log.debug(
								"JPA: Committing the database transaction: {} for entityManager:{}",
								exec, JpaUtil.getEntityManager());
					}
					JpaUtil.getEntityManager().getTransaction().commit();
				} else {
					final Throwable ex = (Throwable) errs.get(0);
					handleException(exec, ex);
				}
			} finally {
				if (JpaUtil.getEntityManager().isOpen()) {
					if (log.isDebugEnabled()) {
						log.debug(
								"JPA: close a database transaction: {} for entityManager:{}",
								exec, JpaUtil.getEntityManager());
					}
					JpaUtil.getEntityManager().close();
				} else if (log.isDebugEnabled()) {
					log.debug(
							"JPA: the database transaction is not open: {} for entityManager:{}",
							exec, JpaUtil.getEntityManager());
				}
			}
		}
	}

	public void init(Execution exec, Execution parent) throws Exception {

		if (parent == null) {
			if (log.isDebugEnabled()) {
				log.debug(
						"JPA: Starting a database transaction: {} for entityManager:{}",
						exec, JpaUtil.getEntityManager());
			}
			JpaUtil.getEntityManager().getTransaction().begin();
		}
	}

	/**
	 * Handles the first error of an execution, before the EntityManager is
	 * closed. The default implementation logs the error and rolls back the
	 * transaction if it is active.
	 *
	 * <p>Application developers can extend this class and override this
	 * method to do other things, such as compensating for permanent changes
	 * made during the conversation and restarting it; what can be done
	 * depends on the application's design.
	 *
	 * @param exec the execution to clean up.
	 * @param ex the error not handled during the execution.
	 */
	protected void handleException(Execution exec, Throwable ex) {
		log.error("Exception occurred during execution cleanup", ex);
		rollback(exec, ex);
	}

	private void rollback(Execution exec, Throwable ex) {
		try {
			if (JpaUtil.getEntityManager().getTransaction().isActive()) {
				if (log.isDebugEnabled()) {
					log.debug(
							"Trying to rollback database transaction after exception:{}",
							String.valueOf(ex));
				}
				JpaUtil.getEntityManager().getTransaction().rollback();
			}
		} catch (Throwable rbEx) {
			log.error(
					"Could not rollback transaction after exception! Original Exception:\n{}",
					ex, rbEx);
		}
	}

}
