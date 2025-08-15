package com.iut.bbms.dao;

import com.iut.bbms.model.BloodRequest;
import com.iut.bbms.model.RequestStatus;
import java.sql.SQLException;
import java.util.List;

public interface RequestDao {
    long create(BloodRequest r) throws SQLException;
    BloodRequest findById(long id) throws SQLException;
    List<BloodRequest> findByStatus(RequestStatus status) throws SQLException;
    void updateStatus(long requestId, RequestStatus status) throws SQLException;
}
