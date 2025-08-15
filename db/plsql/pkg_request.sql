CREATE OR REPLACE PACKAGE PKG_REQUEST AS
  FUNCTION PROCESS_REQUEST(p_request_id IN NUMBER) RETURN VARCHAR2;
END PKG_REQUEST;
/
CREATE OR REPLACE PACKAGE BODY PKG_REQUEST AS
  FUNCTION PROCESS_REQUEST(p_request_id IN NUMBER) RETURN VARCHAR2 IS
    v_type VARCHAR2(5);
    v_needed NUMBER;
    v_status VARCHAR2(20);
    v_inv_id NUMBER;
  BEGIN
    SELECT blood_type, units_needed, status INTO v_type, v_needed, v_status FROM blood_request WHERE request_id = p_request_id FOR UPDATE;
    IF v_status <> 'PENDING' THEN
      RETURN v_status;
    END IF;

    -- Find inventory with case/space-insensitive type and enough units
    SELECT inventory_id INTO v_inv_id
    FROM (
      SELECT inventory_id
      FROM blood_inventory
      WHERE TRIM(UPPER(blood_type)) = TRIM(UPPER(v_type))
        AND units_available >= v_needed
        AND status = 'AVAILABLE'
        AND expiry_date > SYSDATE
      ORDER BY expiry_date
    )
    WHERE ROWNUM = 1;

    UPDATE blood_inventory SET units_available = units_available - v_needed WHERE inventory_id = v_inv_id;

    UPDATE blood_request SET status = 'FULFILLED' WHERE request_id = p_request_id;
    RETURN 'FULFILLED';
  EXCEPTION
    WHEN NO_DATA_FOUND THEN
      UPDATE blood_request SET status = 'REJECTED' WHERE request_id = p_request_id;
      RETURN 'REJECTED';
  END;
END PKG_REQUEST;
/
