package com.example.b4s13.repository;

import com.example.b4s13.model.Medicine;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class MedicineRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public List<Medicine> findExpiredMedicines(Date today) {
        Session session = sessionFactory.getCurrentSession();

        String hql = "FROM Medicine m WHERE m.expiryDate < :today";

        return session.createQuery(hql, Medicine.class)
                .setParameter("today", today)
                .getResultList();
    }
}
