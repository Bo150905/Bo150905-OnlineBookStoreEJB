/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bean;

import entities.Categories;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 *
 * @author Admin
 */
@Stateless
public class CategoriesFacade extends AbstractFacade<Categories> {

    @PersistenceContext(unitName = "OnlineBookStorePU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public CategoriesFacade() {
        super(Categories.class);
    }

    public List<Categories> searchByName(String keyword) {
        return em.createQuery("SELECT c FROM Categories c WHERE LOWER(c.name) LIKE :kw", Categories.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    @Override
    public List<Categories> findAll() {
        return em.createQuery("SELECT c FROM Categories c", Categories.class).getResultList();
    }

    public List<Categories> findRange(int start, int size) {
        return em.createQuery("SELECT c FROM Categories c ORDER BY c.categoryId DESC", Categories.class)
                .setFirstResult(start)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public int count() {
        return ((Long) em.createQuery("SELECT COUNT(c) FROM Categories c").getSingleResult()).intValue();
    }

    public List<Categories> searchByNamePaged(String keyword, int start, int size) {
        return em.createQuery("SELECT c FROM Categories c WHERE c.name LIKE :kw ORDER BY c.categoryId DESC", Categories.class)
                .setParameter("kw", "%" + keyword + "%")
                .setFirstResult(start)
                .setMaxResults(size)
                .getResultList();
    }

    public int countByName(String keyword) {
        return ((Long) em.createQuery("SELECT COUNT(c) FROM Categories c WHERE c.name LIKE :kw")
                .setParameter("kw", "%" + keyword + "%")
                .getSingleResult()).intValue();
    }

}
