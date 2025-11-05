/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bean;

import entities.Books;
import entities.Users;
import entities.Wishlist;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;

/**
 *
 * @author Admin
 */
@Stateless
public class WishlistFacade extends AbstractFacade<Wishlist> {

    @PersistenceContext(unitName = "OnlineBookStorePU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public WishlistFacade() {
        super(Wishlist.class);
    }

    public void addToWishlist(Users user, Books book) {
        List<Wishlist> existing = em.createQuery(
                "SELECT w FROM Wishlist w WHERE w.userId = :user AND w.bookId = :book", Wishlist.class)
                .setParameter("user", user)
                .setParameter("book", book)
                .getResultList();

        if (existing.isEmpty()) {
            Wishlist wishlist = new Wishlist();
            wishlist.setUserId(user);
            wishlist.setBookId(book);
            wishlist.setCreatedAt(new Date());
            em.persist(wishlist);
        }
    }

    public void removeFromWishlist(Users user, Books book) {
        List<Wishlist> list = em.createQuery(
                "SELECT w FROM Wishlist w WHERE w.userId = :user AND w.bookId = :book", Wishlist.class)
                .setParameter("user", user)
                .setParameter("book", book)
                .getResultList();
        for (Wishlist w : list) {
            em.remove(w);
        }
    }

    public List<Wishlist> getUserWishlist(Users user) {
        return em.createQuery(
                "SELECT w FROM Wishlist w WHERE w.userId = :user ORDER BY w.createdAt DESC", Wishlist.class)
                .setParameter("user", user)
                .getResultList();
    }

    public List<Wishlist> searchByUserOrBook(String keyword) {
        return em.createQuery("SELECT w FROM Wishlist w "
                + "WHERE LOWER(w.userId.username) LIKE :kw "
                + "OR LOWER(w.bookId.title) LIKE :kw", Wishlist.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    public List<Wishlist> search(String keyword) {
        return em.createQuery(
                "SELECT w FROM Wishlist w "
                + "WHERE LOWER(w.user.username) LIKE :kw "
                + "OR LOWER(w.book.title) LIKE :kw", Wishlist.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    public List<Wishlist> findByUser(int userId) {
        return em.createQuery("SELECT w FROM Wishlist w WHERE w.userId.userId = :userId", Wishlist.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public boolean exists(int userId, int bookId) {
        Long count = em.createQuery("SELECT COUNT(w) FROM Wishlist w WHERE w.userId.userId = :userId AND w.bookId.bookId = :bookId", Long.class)
                .setParameter("userId", userId)
                .setParameter("bookId", bookId)
                .getSingleResult();
        return count > 0;
    }

    public Wishlist findByUserAndBook(Integer userId, Integer bookId) {
        try {
            return em.createQuery("SELECT w FROM Wishlist w WHERE w.userId.userId = :uid AND w.bookId.bookId = :bid", Wishlist.class)
                    .setParameter("uid", userId)
                    .setParameter("bid", bookId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

}
