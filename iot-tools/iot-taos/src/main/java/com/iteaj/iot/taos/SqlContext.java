package com.iteaj.iot.taos;

import org.springframework.jdbc.core.SqlParameterValue;

import java.util.List;

public class SqlContext {

    private EntityMetas meta;

    private List<SqlParameterValue[]> params;

    public SqlContext(EntityMetas meta, List<SqlParameterValue[]> params) {
        this.meta = meta;
        this.params = params;
    }

    public EntityMetas getMeta() {
        return meta;
    }

    public void setMeta(EntityMetas meta) {
        this.meta = meta;
    }

    public List<SqlParameterValue[]> getParams() {
        return params;
    }

    public void setParams(List<SqlParameterValue[]> params) {
        this.params = params;
    }
}
