package dao;

import model.Inquiry;
import model.Response;
import java.util.*;

/**
 * DataAccess object for Inquiry Responses.
 */
public class ResponseDA {
    private final InquiryDA inquiryDA = new InquiryDA();

    public boolean save(Response response) {
        return inquiryDA.saveResponse(response);
    }

    public List<Response> findByInquiryID(int inquiryID) {
        Inquiry inq = inquiryDA.findInquiryByID(inquiryID);
        return inq != null ? inq.getMessages() : Collections.<Response>emptyList();
    }
}
