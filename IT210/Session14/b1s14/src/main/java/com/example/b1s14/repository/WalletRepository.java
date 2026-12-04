package com.example.b1s14.repository;

import com.example.b1s14.model.Wallet;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;


@Repository
public class WalletRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public Wallet findById(Long id) {
        Session session = sessionFactory.openSession();
        Wallet wallet = session.get(Wallet.class, id);
        session.close();
        return wallet;
    }

    public void update(Wallet wallet) {
        Session session = sessionFactory.openSession();
        session.beginTransaction();
        session.update(wallet);
        session.getTransaction().commit();
        session.close();
    }
}