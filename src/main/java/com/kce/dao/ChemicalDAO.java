package com.kce.dao;

import com.kce.bean.Chemical;
import com.kce.util.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ChemicalDAO {

    public Chemical findChemical(String id) throws Exception {
        Connection connection = DBUtil.getDBConnection();
         PreparedStatement ps = connection.prepareStatement( "select*from CHEMICAL_TBL where Chemical_ID=?");
           ps.setString(1, id);
         ResultSet rs = ps.executeQuery();

        Chemical c = null;
        if (rs.next()) {
            c = new Chemical();
            c.setChemicalID(rs.getString("Chemical_ID"));
            c.setChemicalName(rs.getString("Chemical_Name"));
            c.setCategory(rs.getString("Category"));
            c.setUnitOfMeasure(rs.getString("Unit_Of_Measure"));
            c.setReorderLevel(rs.getBigDecimal("Reorder_Level"));
            c.setHazardLevel(rs.getString("Hazard_Level"));
            c.setShelfLocation(rs.getString("Shelf_Location"));
            c.setStatus(rs.getString("Status"));
        }
        connection.close();
        return c;
    }

    public boolean insertChemical(Chemical c) throws Exception {
        Connection con = DBUtil.getDBConnection();
         PreparedStatement ps = con.prepareStatement("insert into CHEMICAL_TBL values (?,?,?,?,?,?,?,?)");
           ps.setString(1, c.getChemicalID());
           ps.setString(2, c.getChemicalName());
          ps.setString(3, c.getCategory());
          ps.setString(4, c.getUnitOfMeasure());
          ps.setBigDecimal(5, c.getReorderLevel());
          ps.setString(6, c.getHazardLevel());
          ps.setString(7, c.getShelfLocation());
          ps.setString(8, c.getStatus());

        boolean result = ps.executeUpdate() == 1;
        con.close();
        return result;
    }

    public boolean updateChemicalStatus(String id, String status) throws Exception {
        Connection con = DBUtil.getDBConnection();
        PreparedStatement ps = con.prepareStatement("update CHEMICAL_TBL set Status=? WHERE Chemical_ID=?");
        ps.setString(1, status);
        ps.setString(2, id);
        boolean result = ps.executeUpdate() == 1;
        con.close();
        return result;
    }

    public List<Chemical> viewAllChemicals() throws Exception {
        List<Chemical> list = new ArrayList<>();
        Connection con = DBUtil.getDBConnection();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("select * from CHEMICAL_TBL");

        while (rs.next()) {
            Chemical c = new Chemical();
            c.setChemicalID(rs.getString(1));
            c.setChemicalName(rs.getString(2));
            c.setCategory(rs.getString(3));
            c.setUnitOfMeasure(rs.getString(4));
            c.setReorderLevel(rs.getBigDecimal(5));
            c.setHazardLevel(rs.getString(6));
            c.setShelfLocation(rs.getString(7));
            c.setStatus(rs.getString(8));
            list.add(c);
        }
        con.close();
        return list;
    }
}

