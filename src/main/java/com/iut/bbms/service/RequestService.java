package com.iut.bbms.service;

import com.iut.bbms.config.DataSourceFactory;
import com.iut.bbms.model.RequestStatus;

import java.sql.*;

public class RequestService {
    /**
     * Calls PL/SQL procedure PKG_REQUEST.PROCESS_REQUEST to attempt to fulfill a request.
     * Returns resulting status (APPROVED/FULFILLED/REJECTED).
     */
    public RequestStatus processRequest(long requestId) throws SQLException {
        String call = "{ ? = call PKG_REQUEST.PROCESS_REQUEST(?) }";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             CallableStatement cs = c.prepareCall(call)) {
            cs.registerOutParameter(1, Types.VARCHAR);
            cs.setLong(2, requestId);
            cs.execute();
            return RequestStatus.valueOf(cs.getString(1));
        }
    }
}
