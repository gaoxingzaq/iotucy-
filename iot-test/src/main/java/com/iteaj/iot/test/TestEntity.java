package com.iteaj.iot.test;

import com.iteaj.iot.taos.STable;
import com.iteaj.iot.tools.annotation.IotField;
import com.iteaj.iot.tools.annotation.IotTag;

import java.util.Date;

@STable(value = "test", table = "t_${sn}")
public class TestEntity{

    @IotField
    private Date ts;

    @IotField
    private String sn;

    @IotTag
    private String location;

    public Date getTs() {
        return ts;
    }

    public void setTs(Date ts) {
        this.ts = ts;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
