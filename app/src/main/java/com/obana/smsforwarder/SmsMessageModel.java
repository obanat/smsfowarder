
package com.obana.smsforwarder;

public class SmsMessageModel {
    private int id;
    private String address;
    private String body;

    private long date;

    public SmsMessageModel(int id, String address, String body, long date) {
        this.id = id;
        this.address = address;
        this.body = body;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public String getBody() {
        return body;
    }

    public long getDate() {
        return date;
    }
}
