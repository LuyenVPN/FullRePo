package com.example.b3s14.service;

import com.example.b3s14.model.Order;
import com.example.b3s14.model.Product;
import jakarta.persistence.OptimisticLockException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FlashSaleService {

    @Autowired
    private SessionFactory sessionFactory;

    public String buyProduct(Long productId, int quantity) {

        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = session.createQuery(
                            "FROM Product p WHERE p.id = :id", Product.class)
                    .setParameter("id", productId)
                    .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                    .uniqueResult();

            if (product == null) {
                return "Sản phẩm không tồn tại";
            }
            if (product.getStock() < 0) {
                return "Số lượng không được âm";
            }
            if (product.getStock() < quantity) {
                return "Hết hàng";
            }
            Thread.sleep(200);
            product.setStock(product.getStock() - quantity);
            session.update(product);

            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);

            session.save(order);

            tx.commit();
            return "Mua thành công";

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return "Hệ thống đang bận";

        } finally {
            session.close();
        }
    }
}
