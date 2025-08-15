CREATE OR REPLACE PACKAGE PKG_DONATION AS
  FUNCTION PROCESS_DONATION(p_donor_id IN NUMBER, p_bank_id IN NUMBER, p_blood_type IN VARCHAR2, p_units IN NUMBER) RETURN NUMBER;
END PKG_DONATION;
/
CREATE OR REPLACE PACKAGE BODY PKG_DONATION AS
  FUNCTION PROCESS_DONATION(p_donor_id IN NUMBER, p_bank_id IN NUMBER, p_blood_type IN VARCHAR2, p_units IN NUMBER) RETURN NUMBER IS
    v_inv_id NUMBER;
    v_eligible CHAR(1);
  BEGIN
    -- validate donor eligibility
    SELECT eligibility INTO v_eligible FROM donor WHERE donor_id = p_donor_id;
    IF v_eligible <> 'Y' THEN
      RAISE_APPLICATION_ERROR(-20001, 'Donor not eligible');
    END IF;

    v_inv_id := inventory_seq.NEXTVAL;
    INSERT INTO blood_inventory(inventory_id, bank_id, blood_type, units_available, collection_date, expiry_date, status)
    VALUES (v_inv_id, p_bank_id, p_blood_type, p_units, SYSDATE, SYSDATE + 35, 'AVAILABLE');

    UPDATE donor SET last_donation = SYSDATE WHERE donor_id = p_donor_id;

    RETURN v_inv_id;
  EXCEPTION
    WHEN OTHERS THEN
      RAISE;
  END;
END PKG_DONATION;
/
