package com.iut.bbms.service;

import com.iut.bbms.config.DataSourceFactory;

import java.sql.*;

public class DonationService {
    /**
     * Calls PL/SQL procedure PKG_DONATION.PROCESS_DONATION to record a donation.
     * @return generated inventory_id
     */
    public long processDonation(long donorId, long bankId, String bloodType, int units) throws SQLException {
        String call = "{ ? = call PKG_DONATION.PROCESS_DONATION(?, ?, ?, ?) }";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             CallableStatement cs = c.prepareCall(call)) {
            cs.registerOutParameter(1, Types.NUMERIC);
            cs.setLong(2, donorId);
            cs.setLong(3, bankId);
            cs.setString(4, bloodType);
            cs.setInt(5, units);
            cs.execute();
            return cs.getLong(1);
        }
    }
}
