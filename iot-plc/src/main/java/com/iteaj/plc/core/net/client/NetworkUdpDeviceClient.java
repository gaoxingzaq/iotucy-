package com.iteaj.plc.core.net.client;

import com.iteaj.plc.core.net.IReadWriteClient;
import com.iteaj.plc.core.transfer.ByteTransformHelper;
import com.iteaj.plc.core.transfer.IByteTransform;
import com.iteaj.plc.core.types.FunctionOperateExOne;
import com.iteaj.plc.core.types.IDataTransfer;
import com.iteaj.plc.core.types.OperateResult;
import com.iteaj.plc.core.types.OperateResultExOne;
import com.iteaj.plc.utils.I18n;
import com.iteaj.plc.utils.SoftBasic;

public class NetworkUdpDeviceClient extends NetworkUdpClient implements IReadWriteClient {

    public NetworkUdpDeviceClient( ) { }

    /**
     * 一个字单位的数据表示的地址长度，西门子为2，三菱，欧姆龙，modbusTcp就为1，AB PLC无效<br />
     * The address length represented by one word of data, Siemens is 2, Mitsubishi, Omron, modbusTcp is 1, AB PLC is invalid
     */
    protected short WordLength = 1;
    private IByteTransform byteTransform;                // 数据变换的接口


    /**
     * 获取当前的数据变换机制，当你需要从字节数据转换类型数据的时候需要。<br />
     * Get the current data transformation mechanism is required when you need to convert type data from byte data.
     * @return 数据的变换对象
     */
    public IByteTransform getByteTransform() {
        return byteTransform;
    }

    /**
     * 设置当前的数据变换机制，当你需要从字节数据转换类型数据的时候需要。<br />
     * Set the current data transformation mechanism is required when you need to convert type data from byte data.
     * @param transform 数据变换
     */
    public void setByteTransform(IByteTransform transform) {
        byteTransform = transform;
    }


    // region Read Write Bytes bool

    public OperateResultExOne<byte[]> read(String address, short length) {
        return new OperateResultExOne<byte[]>(I18n.errorConst.NotSupportedFunction());
    }

    public OperateResult write(String address, byte[] value) {
        return new OperateResult(I18n.errorConst.NotSupportedFunction());
    }


    public OperateResultExOne<boolean[]> readBool(String address, short length) {
        return new OperateResultExOne<boolean[]>(I18n.errorConst.NotSupportedFunction());
    }

    public OperateResultExOne<Boolean> readBool(String address) {
        OperateResultExOne<boolean[]> read = readBool(address, (short) 1);
        if (!read.IsSuccess) return OperateResultExOne.CreateFailedResult(read);

        return OperateResultExOne.CreateSuccessResult(read.Content[0]);
    }

    public OperateResult write(String address, boolean[] value) {
        return new OperateResult(I18n.errorConst.NotSupportedFunction());
    }

    public OperateResult write(String address, boolean value) {
        return write(address, new boolean[]{value});
    }

    // endregion

    public <T extends IDataTransfer> OperateResultExOne<T> readCustomer(String address, Class<T> tClass) {
        OperateResultExOne<T> result = new OperateResultExOne<T>();
        T Content;
        try {
            Content = tClass.newInstance();
        } catch (Exception ex) {
            Content = null;
        }
        OperateResultExOne<byte[]> read = read(address, Content.getReadCount());
        if (read.IsSuccess) {
            Content.ParseSource(read.Content);
            result.Content = Content;
            result.IsSuccess = true;
        } else {
            result.ErrorCode = read.ErrorCode;
            result.Message = read.Message;
        }
        return result;
    }

    public <T extends IDataTransfer> OperateResult writeCustomer(String address, T data) {
        return write(address, data.ToSource());
    }

    public OperateResultExOne<Short> readInt16(String address) {
        OperateResultExOne<short[]> read = readInt16(address, (short) 1);
        if (!read.IsSuccess)
            return OperateResultExOne.CreateFailedResult(read);
        else
            return OperateResultExOne.<Short>CreateSuccessResult(read.Content[0]);
    }

    public OperateResultExOne<short[]> readInt16(String address, final short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, (short) (length * WordLength)), new FunctionOperateExOne<byte[], short[]>() {
            @Override
            public short[] Action(byte[] content) {
                return getByteTransform().TransInt16(content, 0, length);
            }
        });
    }

    public OperateResultExOne<Integer> readUInt16(String address) {
        OperateResultExOne<int[]> read = readUInt16(address, (short) 1);
        if (!read.IsSuccess)
            return OperateResultExOne.CreateFailedResult(read);
        else
            return OperateResultExOne.<Integer>CreateSuccessResult(read.Content[0]);
    }

    public OperateResultExOne<int[]> readUInt16(String address, final short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, (short) (length * WordLength)), new FunctionOperateExOne<byte[], int[]>() {
            @Override
            public int[] Action(byte[] content) {
                return getByteTransform().TransUInt16(content, 0, length);
            }
        });
    }

    public OperateResultExOne<Integer> readInt32(String address) {
        OperateResultExOne<int[]> read = readInt32(address, (short) 1);
        if (!read.IsSuccess)
            return OperateResultExOne.CreateFailedResult(read);
        else
            return OperateResultExOne.<Integer>CreateSuccessResult(read.Content[0]);
    }

    public OperateResultExOne<int[]> readInt32(String address, final short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, (short) (length * WordLength * 2)), new FunctionOperateExOne<byte[], int[]>() {
            @Override
            public int[] Action(byte[] content) {
                return getByteTransform().TransInt32(content, 0, length);
            }
        });
    }

    public OperateResultExOne<Long> readUInt32(String address) {
        OperateResultExOne<long[]> read = readUInt32(address, (short) 1);
        if (!read.IsSuccess)
            return OperateResultExOne.CreateFailedResult(read);
        else
            return OperateResultExOne.<Long>CreateSuccessResult(read.Content[0]);
    }

    public OperateResultExOne<long[]> readUInt32(String address, final short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, (short) (length * WordLength * 2)), new FunctionOperateExOne<byte[], long[]>() {
            @Override
            public long[] Action(byte[] content) {
                return getByteTransform().TransUInt32(content, 0, length);
            }
        });
    }

    public OperateResultExOne<Float> eadFloat(String address) {
        OperateResultExOne<float[]> read = eadFloat(address, (short) 1);
        if (!read.IsSuccess)
            return OperateResultExOne.CreateFailedResult(read);
        else
            return OperateResultExOne.<Float>CreateSuccessResult(read.Content[0]);
    }

    public OperateResultExOne<float[]> eadFloat(String address, final short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, (short) (length * WordLength * 2)), new FunctionOperateExOne<byte[], float[]>() {
            @Override
            public float[] Action(byte[] content) {
                return getByteTransform().TransSingle(content, 0, length);
            }
        });
    }

    public OperateResultExOne<Long> readInt64(String address) {
        OperateResultExOne<long[]> read = readInt64(address, (short) 1);
        if (!read.IsSuccess)
            return OperateResultExOne.CreateFailedResult(read);
        else
            return OperateResultExOne.<Long>CreateSuccessResult(read.Content[0]);
    }

    public OperateResultExOne<long[]> readInt64(String address, final short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, (short) (length * WordLength * 4)), new FunctionOperateExOne<byte[], long[]>() {
            @Override
            public long[] Action(byte[] content) {
                return getByteTransform().TransInt64(content, 0, length);
            }
        });
    }

    public OperateResultExOne<Double> readDouble(String address) {
        OperateResultExOne<double[]> read = readDouble(address, (short) 1);
        if (!read.IsSuccess)
            return OperateResultExOne.CreateFailedResult(read);
        else
            return OperateResultExOne.<Double>CreateSuccessResult(read.Content[0]);
    }

    public OperateResultExOne<double[]> readDouble(String address, final short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, (short) (length * WordLength * 4)), new FunctionOperateExOne<byte[], double[]>() {
            @Override
            public double[] Action(byte[] content) {
                return getByteTransform().TransDouble(content, 0, length);
            }
        });
    }

    public OperateResultExOne<String> readString(String address, short length) {
        return ByteTransformHelper.GetResultFromBytes(read(address, length), new FunctionOperateExOne<byte[], String>() {
            @Override
            public String Action(byte[] content) {
                return getByteTransform().TransString(content, 0, content.length, "ascii");
            }
        });
    }

    public OperateResultExOne<String> readString(String address, short length, final String encoding) {
        return ByteTransformHelper.GetResultFromBytes(read(address, length), new FunctionOperateExOne<byte[], String>() {
            @Override
            public String Action(byte[] content) {
                return getByteTransform().TransString(content, 0, content.length, encoding);
            }
        });
    }

    public OperateResult write(String address, short[] values) {
        return write(address, getByteTransform().TransByte(values));
    }

    public OperateResult write(String address, short value) {
        return write(address, new short[]{value});
    }

    public OperateResult write(String address, int[] values) {
        return write(address, getByteTransform().TransByte(values));
    }

    public OperateResult write(String address, int value) {
        return write(address, new int[]{value});
    }

    public OperateResult write(String address, float[] values) {
        return write(address, getByteTransform().TransByte(values));
    }

    public OperateResult write(String address, float value) {
        return write(address, new float[]{value});
    }

    public OperateResult write(String address, long[] values) {
        return write(address, getByteTransform().TransByte(values));
    }

    public OperateResult write(String address, long value) {
        return write(address, new long[]{value});
    }

    public OperateResult write(String address, double[] values) {
        return write(address, getByteTransform().TransByte(values));
    }

    public OperateResult write(String address, double value) {
        return write(address, new double[]{value});
    }

    public OperateResult write(String address, String value) {
        return write(address, value, "US-ASCII");
    }

    public OperateResult write(String address, String value, String encoding) {
        byte[] temp = getByteTransform().TransByte(value, encoding);
        if (WordLength == 1) temp = SoftBasic.ArrayExpandToLengthEven(temp);
        return write(address, temp);
    }

    public OperateResult write(String address, String value, int length) {
        return write(address, value, length, "US-ASCII");
    }

    public OperateResult write(String address, String value, int length, String encoding) {
        byte[] temp = getByteTransform().TransByte(value, encoding);
        if (WordLength == 1) temp = SoftBasic.ArrayExpandToLengthEven(temp);
        temp = SoftBasic.ArrayExpandToLength(temp, length);
        return write(address, temp);
    }

    @Override
    public String toString() {
        return "NetworkUdpDeviceBase<" + getByteTransform().getClass().toString() + ">[" + getIpAddress() + ":" + getPort() + "]";
    }
}
