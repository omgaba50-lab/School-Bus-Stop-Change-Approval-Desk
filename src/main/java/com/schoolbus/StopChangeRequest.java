package com.schoolbus;

public class StopChangeRequest {
    private int requestId;
    private int studentId;
    private String oldStop;
    private String newStop;
    private String requestType;
    private String effectiveDate;
    private String endDate;
    private String status;

    public StopChangeRequest(int requestId, int studentId, String oldStop,
            String newStop, String requestType, String effectiveDate,
            String endDate, String status) {
        this.requestId = requestId;
        this.studentId = studentId;
        this.oldStop = oldStop;
        this.newStop = newStop;
        this.requestType = requestType;
        this.effectiveDate = effectiveDate;
        this.endDate = endDate;
        this.status = status;
    }

    public int getRequestId() { return requestId; }
    public int getStudentId() { return studentId; }
    public String getOldStop() { return oldStop; }
    public String getNewStop() { return newStop; }
    public String getRequestType() { return requestType; }
    public String getEffectiveDate() { return effectiveDate; }
    public String getEndDate() { return endDate; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return "Request ID: " + requestId + " | Student ID: " + studentId
                + " | " + oldStop + " -> " + newStop
                + " | Type: " + requestType + " | Effective: " + effectiveDate
                + (endDate == null ? "" : " | End: " + endDate)
                + " | Status: " + status;
    }
}
