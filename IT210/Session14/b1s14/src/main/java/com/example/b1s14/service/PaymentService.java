package com.example.b1s14.service;

import com.example.b1s14.model.Order;
import com.example.b1s14.model.Wallet;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class PaymentService {

    @Autowired
    private SessionFactory sessionFactory;

    public void processPayment(Long orderId, Long walletId, double amount) {

        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Order order = session.get(Order.class, orderId);
            order.setStatus("PAID");
            session.update(order);

            if (false) throw new RuntimeException("Lỗi thanh toán");

            Wallet wallet = session.get(Wallet.class, walletId);
            wallet.setBalance(wallet.getBalance() - amount);
            session.update(wallet);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println(e.getMessage());
        } finally {
            session.close();
        }
    }
}
