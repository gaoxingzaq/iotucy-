package com.iteaj.iot.taos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.util.CollectionUtils;

import java.util.*;

public class SqlContext implements Runnable {

    private EntityMetas meta;

    private TaosHandle taosHandle;

    private JdbcTemplate jdbcTemplate;

    private LinkedList<EntitySql> entitySqls;

    private static final String Insert = "insert into ";
    private static Logger logger = LoggerFactory.getLogger(SqlContext.class);

    public SqlContext(EntityMetas meta) {
        this.meta = meta;
        this.entitySqls = new LinkedList<>();
    }

    public SqlContext addEntitySql(EntitySql entitySql) {
        this.entitySqls.add(entitySql);
        return this;
    }

    public SqlContext addEntitySql(Collection collection) {
        this.entitySqls.addAll(collection);
        return this;
    }

    public SqlContext addEntitySql(String tableName, List<SqlParameterValue> values) {
        return this.addEntitySql(new EntitySql(tableName, values));
    }

    /**
     * 批量任务
     * @param maxNum 最大条数
     * @return
     */
    public SqlExecContext getExecContext(int maxNum) {
        StringBuilder sb = new StringBuilder(Insert);
        EntityMetas meta = this.getMeta();

        synchronized (this) {
            int size = this.entitySqls.size();
            if (CollectionUtils.isEmpty(this.entitySqls)) {
                return null;
            }

            int execCount = size > maxNum ? maxNum : size;
            List<EntitySql> execEntitySql = this.entitySqls.subList(0, execCount);

            Map<String, List<EntitySql>> stringListMap = new HashMap<>();
            List<SqlParameterValue> parameterValues = new ArrayList<>();

            execEntitySql.forEach(item -> {
                List<EntitySql> entitySqls = stringListMap.get(item.getTableName());
                if (entitySqls == null) {
                    stringListMap.put(item.getTableName(), entitySqls = new ArrayList<>());
                }

                entitySqls.add(item);
            });

            execEntitySql.clear();

            stringListMap.forEach((tableName, entitySqls) -> {
                sb.append(tableName);
                if (meta.getTagInsertSql() != null) {
                    sb.append(" ").append(meta.getTagInsertSql()).append(" tags ").append(meta.getTagParamSql());
                    List<SqlParameterValue> tagParams = meta.getTagParams(tableName);
                    parameterValues.addAll(tagParams);
                }

                sb.append(" ").append(meta.getInsertSql()).append(" values ");
                entitySqls.forEach(item -> {
                    sb.append(meta.getParamSql()).append(" ");
                    parameterValues.addAll(item.getValues());
                });
            });

            return new SqlExecContext(sb, parameterValues.stream().toArray(SqlParameterValue[]::new), execCount, this.entitySqls.size());
        }
    }

    /**
     * 单条执行
     * @param tableName
     * @param entity
     * @return
     */
    public SqlExecContext getExecContext(String tableName, Object entity) {
        StringBuilder sb = new StringBuilder(Insert).append(tableName).append(" ");
        List<SqlParameterValue> parameterValues = new ArrayList<>();
        if(this.getMeta().getsTable().using()) { // 数据表不存在自动创建
            if(!CollectionUtils.isEmpty(this.getMeta().getTags())) { // 使用tags创建
                sb.append(meta.getTagInsertSql()).append(" tags ").append(meta.getTagParamSql());
                parameterValues.addAll(meta.getTagParams(tableName));
            } else {
                sb.append(meta.getTagInsertSql());
            }
        }

        sb.append(" ").append(meta.getInsertSql()).append(" values ").append(meta.getParamSql());
        parameterValues.addAll(this.meta.getParams(entity));

        // 默认执行1条
        return new SqlExecContext(sb, parameterValues.stream().toArray(SqlParameterValue[]::new), 1, 0);
    }

    @Override
    public void run() {
        try {
            int maxOfPeer = this.getTaosHandle().maxOfPeer();
            do {
                // 获取每次执行的最大条数
                SqlExecContext execContext = this.getExecContext(maxOfPeer);
                if(execContext == null) return;

                this.doUpdate(execContext);
            } while (this.entitySqls.size() > maxOfPeer);

        } catch (Exception e) {
            logger.error("写入Sql失败", e);
        }
    }

    public void update(String tableName, Object entity) {
        this.doUpdate(this.getExecContext(tableName, entity));
    }

    protected void doUpdate(SqlExecContext context) {
        try {
            jdbcTemplate.update(context.getSql().toString(), context.getValues());
            writeLogger(context, null);
        } catch (DataAccessException e) {
            this.writeLogger(context, e);
        }
    }

    private void writeLogger(SqlExecContext execContext, Throwable cause) {
        if (logger.isTraceEnabled()) {
            StringBuilder sb = new StringBuilder();
            for (SqlParameterValue value : execContext.getValues()) {
                sb.append(value.getValue()).append(", ");
            }

            logger.trace("TAOS适配 数据入库 - 入库/剩余(条)：{}/{} - \r\n\t    Sql：{} \r\n\t params：{}"
                    , execContext.getCount(), execContext.getRemain(), execContext.getSql().toString(), sb.substring(0, sb.length() - 2), cause);
        }
    }

    public EntityMetas getMeta() {
        return meta;
    }

    public void setMeta(EntityMetas meta) {
        this.meta = meta;
    }

    public LinkedList<EntitySql> getEntitySqls() {
        return entitySqls;
    }

    public void setEntitySqls(LinkedList<EntitySql> entitySqls) {
        this.entitySqls = entitySqls;
    }

    public TaosHandle getTaosHandle() {
        return taosHandle;
    }

    public void setTaosHandle(TaosHandle taosHandle) {
        this.taosHandle = taosHandle;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
}
