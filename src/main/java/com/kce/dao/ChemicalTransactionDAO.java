package com.kce.dao;

import com.kce.bean.ChemicalTransaction;
import com.kce.util.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChemicalTransactionDAO {

    public int generateTransactionID() throws Exception {
        Connection con = DBUtil.getDBConnection();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(
                "Select NVL(MAX(Transaction_ID),0)+1 from CHEMICAL_TXN_TBL");
        rs.next();
        int id = rs.getInt(1);
        con.close();
        return id;
    }

    public boolean insertTransaction(ChemicalTransaction txn) throws Exception {
        Connection con = DBUtil.getDBConnection();
        PreparedStatement ps = con.prepareStatement(
            "insert into CHEMICAL_TXN_TBL values (?,?,?,?,?,?,?,?,?)");

        ps.setInt(1, txn.getTransactionID());
        ps.setString(2, txn.getChemicalID());
        ps.setString(3, txn.getTransactionType());
        ps.setDate(4, txn.getTransactionDate());
        ps.setBigDecimal(5, txn.getQuantity());
        ps.setString(6, txn.getIssuedToOrUsedBy());
        ps.setString(7, txn.getPurposeOrReference());
        ps.setBigDecimal(8, txn.getRunningBalanceHint());
        ps.setString(9, txn.getRemarks());

        boolean result = ps.executeUpdate() == 1;
        con.close();
        return result;
    }

    public BigDecimal calculateCurrentStock(String chemicalID) throws Exception {
        Connection con = DBUtil.getDBConnection();
        PreparedStatement ps = con.prepareStatement(
            """
            select NVL(SUM(
                CASE 
                    WHEN Transaction_Type IN ('OPENING','RETURN','ADJUSTMENT')
                        THEN Quantity
                    WHEN Transaction_Type = 'ISSUE'
                        THEN -Quantity
                END
            ),0)
            from CHEMICAL_TXN_TBL
            where CHEMICAL_ID = ?
            """);

        ps.setString(1, chemicalID);
        ResultSet rs = ps.executeQuery();
        rs.next();
        BigDecimal stock = rs.getBigDecimal(1);
        con.close();
        return stock;
    }

    public List<ChemicalTransaction> findTransactionsByChemical(String chemicalID)
            throws Exception {

        List<ChemicalTransaction> list = new ArrayList<>();
        Connection con = DBUtil.getDBConnection();
        PreparedStatement ps = con.prepareStatement(
            "select * from CHEMICAL_TXN_TBL where Chemical_ID=? ORDER BY Transaction_Date, Transaction_ID");

        ps.setString(1, chemicalID);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            ChemicalTransaction t = new ChemicalTransaction();
            t.setTransactionID(rs.getInt(1));
            t.setChemicalID(rs.getString(2));
            t.setTransactionType(rs.getString(3));
            t.setTransactionDate(rs.getDate(4));
            t.setQuantity(rs.getBigDecimal(5));
            t.setIssuedToOrUsedBy(rs.getString(6));
            t.setPurposeOrReference(rs.getString(7));
            t.setRunningBalanceHint(rs.getBigDecimal(8));
            t.setRemarks(rs.getString(9));
            list.add(t);
        }
        con.close();
        return list;
    }

    public List<ChemicalTransaction> findTransactionsByDateRange(
            Date from, Date to) throws Exception {

        List<ChemicalTransaction> list = new ArrayList<>();
        Connection con = DBUtil.getDBConnection();
        PreparedStatement ps = con.prepareStatement(
            """
            select * from CHEMICAL_TXN_TBL
            where Transaction_Date BETWEEN ? AND ?
            ORDER BY Transaction_Date
            """);

        ps.setDate(1, from);
        ps.setDate(2, to);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            ChemicalTransaction t = new ChemicalTransaction();
            t.setTransactionID(rs.getInt(1));
            t.setChemicalID(rs.getString(2));
            t.setTransactionType(rs.getString(3));
            t.setTransactionDate(rs.getDate(4));
            t.setQuantity(rs.getBigDecimal(5));
            t.setIssuedToOrUsedBy(rs.getString(6));
            t.setPurposeOrReference(rs.getString(7));
            t.setRunningBalanceHint(rs.getBigDecimal(8));
            t.setRemarks(rs.getString(9));
            list.add(t);
        }
        con.close();
        return list;
    }
}
