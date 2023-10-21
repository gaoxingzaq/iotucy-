package com.iteaj.iot.plc;

public class PLCUtils {

    /**
     * 根据字符串内容，获取当前的位索引地址，例如输入 6,返回6，输入15，返回15，输入B，返回11
     * @param bit 位字符串
     * @return 结束数据
     */
    public static int calculateBitStartIndex( String bit ) {
        if (bit.contains("A") || bit.contains("B") || bit.contains("C") || bit.contains("D") || bit.contains("E") || bit.contains("F")) {
            return Integer.parseInt(bit, 16);
        } else {
            return Integer.parseInt(bit);
        }
    }
}
