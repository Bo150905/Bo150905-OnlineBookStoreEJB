/*
     * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
     * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bean;

import entities.Books;
import entities.Reviews;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 *
 * @author Admin
 */
@Stateless
public class ReviewsFacade extends AbstractFacade<Reviews> {

    @PersistenceContext(unitName = "OnlineBookStorePU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ReviewsFacade() {
        super(Reviews.class);
    }

    public List<Reviews> findByBookId(int bookId) {
        return em.createQuery("SELECT r FROM Reviews r WHERE r.bookId.bookId = :bookId ORDER BY r.createdAt DESC", Reviews.class)
                .setParameter("bookId", bookId)
                .getResultList();
    }

    public Books findBookById(int bookId) {
        return em.find(Books.class, bookId);
    }
}
