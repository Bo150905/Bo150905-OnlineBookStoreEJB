/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bean;

import entities.Authors;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 *
 * @author Admin
 */
@Stateless
public class AuthorsFacade extends AbstractFacade<Authors> {

    @PersistenceContext(unitName = "OnlineBookStorePU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AuthorsFacade() {
        super(Authors.class);
    }

    public List<Authors> searchByName(String keyword) {
        return em.createQuery("SELECT a FROM Authors a WHERE a.name LIKE :kw OR a.country LIKE :kw", Authors.class)
                .setParameter("kw", "%" + keyword + "%")
                .getResultList();
    }

    @Override
    public List<Authors> findRange(int[] range) {
        return em.createQuery("SELECT a FROM Authors a ORDER BY a.authorId DESC", Authors.class)
                .setFirstResult(range[0])
                .setMaxResults(range[1] - range[0])
                .getResultList();
    }

    public List<Authors> searchAuthors(String keyword, int page, int pageSize) {
        return em.createQuery("SELECT a FROM Authors a WHERE LOWER(a.name) LIKE :kw ORDER BY a.authorId DESC", Authors.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .setFirstResult((page - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    public int countSearchAuthors(String keyword) {
        Long count = em.createQuery("SELECT COUNT(a) FROM Authors a WHERE LOWER(a.name) LIKE :kw", Long.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getSingleResult();
        return count.intValue();
    }

    public List<Authors> findRange(int start, int size) {
        return em.createQuery("SELECT a FROM Authors a ORDER BY a.authorId DESC", Authors.class)
                .setFirstResult(start)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public int count() {
        return ((Long) em.createQuery("SELECT COUNT(a) FROM Authors a").getSingleResult()).intValue();
    }

    public List<Authors> searchByNamePaged(String keyword, int start, int size) {
        return em.createQuery("SELECT a FROM Authors a WHERE a.name LIKE :kw ORDER BY a.authorId DESC", Authors.class)
                .setParameter("kw", "%" + keyword + "%")
                .setFirstResult(start)
                .setMaxResults(size)
                .getResultList();
    }

    public int countByName(String keyword) {
        return ((Long) em.createQuery("SELECT COUNT(a) FROM Authors a WHERE a.name LIKE :kw")
                .setParameter("kw", "%" + keyword + "%")
                .getSingleResult()).intValue();
    }

}
