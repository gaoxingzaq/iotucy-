package com.iteaj.iot.taos;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用来声明超级表名, 可以自动创建数据表
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE })
public @interface STable {

    /**
     * 超级表表名
     * @return 返回超级表表名, 如果没有超级表请使用空字符串：""
     */
    String value();

    /**
     * 数据表表名 使用SpEL表达式
     * @see SpELContext
     * @return
     */
    String table();

    /**
     * 自动创建数据表(如果数据表不存在)
     * @return
     */
    boolean auto() default false;

    /**
     * 用来解析tags值, 解析器的名称必须可以通过spring容器获取得到
     * e.g: INSERT INTO d21001 USING meters TAGS ('Beijing.Chaoyang', 2)
     * @see TagsResolver
     * @return
     */
    String tagsResolver() default "";
}
