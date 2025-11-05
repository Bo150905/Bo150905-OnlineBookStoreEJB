/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bean;

import entities.Books;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 *
 * @author Admin
 */
@Stateless
public class BooksFacade extends AbstractFacade<Books> {

    @PersistenceContext(unitName = "OnlineBookStorePU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public BooksFacade() {
        super(Books.class);
    }

    public List<Books> search(String keyword) {
        return em.createQuery("SELECT b FROM Books b WHERE b.title LIKE :kw OR b.author LIKE :kw", Books.class)
                .setParameter("kw", "%" + keyword + "%")
                .getResultList();
    }

    @Override
    public List<Books> findAll() {
        return em.createQuery("SELECT b FROM Books b ORDER BY b.createdAt DESC", Books.class)
                .getResultList();
    }

    @Override
    public Books find(Object id) {
        if (id == null) {
            return null;
        }
        return em.find(Books.class, id);
    }

    public long countBooks() {
        return em.createQuery("SELECT COUNT(b) FROM Books b", Long.class)
                .getSingleResult();
    }

    public List<Books> findRange(int start, int max) {
        return em.createQuery("SELECT b FROM Books b ORDER BY b.bookId DESC", Books.class)
                .setFirstResult(start)
                .setMaxResults(max)
                .getResultList();
    }

    public List<Books> searchByKeyword(String keyword) {
        return em.createQuery(
                "SELECT b FROM Books b WHERE LOWER(b.title) LIKE :kw OR LOWER(b.author) LIKE :kw",
                Books.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    public List<Books> findByCategory(int categoryId) {
        return em.createQuery(
                "SELECT b FROM Books b WHERE b.categoryId.categoryId = :catId", Books.class)
                .setParameter("catId", categoryId)
                .getResultList();
    }

    public List<Books> findByAuthor(int authorId) {
        return em.createQuery(
                "SELECT b FROM Books b WHERE b.authorId.authorId = :authId", Books.class)
                .setParameter("authId", authorId)
                .getResultList();
    }

    public List<Books> findByCategoryAndAuthor(int categoryId, int authorId) {
        return em.createQuery(
                "SELECT b FROM Books b WHERE b.categoryId.categoryId = :catId AND b.authorId.authorId = :authId",
                Books.class)
                .setParameter("catId", categoryId)
                .setParameter("authId", authorId)
                .getResultList();
    }

    public List<Books> searchByKeywordAndCategory(String keyword, int categoryId) {
        return em.createQuery(
                "SELECT b FROM Books b WHERE LOWER(b.title) LIKE :kw AND b.categoryId.categoryId = :catId",
                Books.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .setParameter("catId", categoryId)
                .getResultList();
    }

    public List<Books> searchByKeywordAndAuthor(String keyword, int authorId) {
        return em.createQuery(
                "SELECT b FROM Books b WHERE LOWER(b.title) LIKE :kw AND b.authorId.authorId = :authId",
                Books.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .setParameter("authId", authorId)
                .getResultList();
    }

    public List<Books> searchByKeywordCategoryAndAuthor(String keyword, int categoryId, int authorId) {
        return em.createQuery(
                "SELECT b FROM Books b WHERE LOWER(b.title) LIKE :kw AND b.categoryId.categoryId = :catId AND b.authorId.authorId = :authId",
                Books.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .setParameter("catId", categoryId)
                .setParameter("authId", authorId)
                .getResultList();
    }

    @Override
    public List<Books> findRange(int[] range) {
        return em.createQuery("SELECT b FROM Books b ORDER BY b.bookId DESC", Books.class)
                .setFirstResult(range[0])
                .setMaxResults(range[1] - range[0])
                .getResultList();
    }

    @Override
    public int count() {
        Long count = em.createQuery("SELECT COUNT(b) FROM Books b", Long.class)
                .getSingleResult();
        return count.intValue();
    }

    public List<Books> searchBooks(String keyword, int page, int pageSize) {
        return em.createQuery("SELECT b FROM Books b WHERE LOWER(b.title) LIKE :kw OR LOWER(b.authorId.name) LIKE :kw ORDER BY b.bookId DESC", Books.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .setFirstResult((page - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    public int countSearchBooks(String keyword) {
        Long count = em.createQuery("SELECT COUNT(b) FROM Books b WHERE LOWER(b.title) LIKE :kw OR LOWER(b.authorId.name) LIKE :kw", Long.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getSingleResult();
        return count.intValue();
    }

    public long countByCategory(int categoryId) {
        return em.createQuery(
                "SELECT COUNT(b) FROM Books b WHERE b.categoryId.categoryId = :catId", Long.class)
                .setParameter("catId", categoryId)
                .getSingleResult();
    }

    public long countByAuthor(int authorId) {
        return em.createQuery(
                "SELECT COUNT(b) FROM Books b WHERE b.authorId.authorId = :authorId", Long.class)
                .setParameter("authorId", authorId)
                .getSingleResult();
    }

}
