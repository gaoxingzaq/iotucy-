package com.iteaj.iot.plc;

public interface DataTransfer {

    short toShort(byte[] bytes, int offset);

    byte[] fromShort(short value);

    int toUShort(byte[] bytes, int offset);

    byte[] fromUShort(int value);

    int toInt(byte[] bytes, int offset);

    byte[] fromInt(int value);

    long toUInt(byte[] bytes, int offset);

    byte[] fromUInt(long value);

    long toLong(byte[] bytes, int offset);

    byte[] fromLong(long value);

    float toFloat(byte[] bytes, int offset);

    byte[] fromFloat(float value);

    double toDouble(byte[] bytes, int offset);

    byte[] fromDouble(double value);
}
