package com.kce.service;

import com.kce.bean.*;
import com.kce.dao.*;
import com.kce.util.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;

public class LabInventoryService {

    private ChemicalDAO chemicalDAO = new ChemicalDAO();
    private ChemicalTransactionDAO txnDAO = new ChemicalTransactionDAO();

    public boolean registerNewChemicalWithOpeningStock(
            Chemical c, BigDecimal openingQty, Date date)
            throws Exception {

        if (c.getChemicalID() == null || c.getChemicalID().isEmpty())
            throw new ValidationException("Chemical ID cannot be blank");

        if (openingQty.compareTo(BigDecimal.ZERO) < 0)
            throw new ValidationException("Opening quantity cannot be negative");

        if (chemicalDAO.findChemical(c.getChemicalID()) != null)
            throw new ValidationException("Chemical already exists");

        Connection con = DBUtil.getDBConnection();
        con.setAutoCommit(false);

        try {
            chemicalDAO.insertChemical(c);

            ChemicalTransaction txn = new ChemicalTransaction();
            txn.setTransactionID(txnDAO.generateTransactionID());
            txn.setChemicalID(c.getChemicalID());
            txn.setTransactionType("OPENING");
            txn.setTransactionDate(date);
            txn.setQuantity(openingQty);
            txn.setRunningBalanceHint(openingQty);

            txnDAO.insertTransaction(txn);
            con.commit();
            return true;
        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }
}
