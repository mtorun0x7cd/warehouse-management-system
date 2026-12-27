package wawi.datenhaltung.wawidbmodel.service;

import javax.persistence.EntityManager;

/**
 *
 * @author the organisers of the course; see NOTICE
 */
public interface IDatabase {	
	public EntityManager getEntityManager();
	public void useDevPU();
	public void useProdPU();
	public String getCurrentPU();
}
