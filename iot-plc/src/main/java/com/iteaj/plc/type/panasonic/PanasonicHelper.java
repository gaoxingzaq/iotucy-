package com.iteaj.plc.type.panasonic;

import com.iteaj.plc.core.types.OperateResultExOne;
import com.iteaj.plc.core.types.OperateResultExTwo;
import com.iteaj.plc.utils.ByteUtil;
import com.iteaj.plc.utils.I18n;
import com.iteaj.plc.utils.SoftBasic;

/**
 * 松下PLC的辅助类，提供了基本的辅助方法，用于解析地址，计算校验和，创建报文
 */
public class PanasonicHelper {

    private static String CalculateCrc( StringBuilder sb )
    {
        byte tmp = 0;
        tmp = (byte)sb.charAt(0);
        for (int i = 1; i < sb.length(); i++)
        {
            tmp ^= (byte)sb.charAt(i);
        }
        return SoftBasic.ByteToHexString( new byte[] { tmp } );
    }

    /**
     * 位地址转换方法，101等同于10.1等同于10*16+1=161
     * @param address 地址信息
     * @return 实际的位地址信息
     */
    public static int CalculateComplexAddress( String address )
    {
        int add = 0;
        if (!address.contains("."))
        {
            if(address.length() == 1)
                add = Integer.parseInt( address, 16 );
            else
                add = Integer.parseInt( address.substring( 0, address.length() - 1 ) ) * 16 + Integer.parseInt( address.substring( address.length() - 1 ), 16 );
        }
        else
        {
            add = Integer.parseInt( address.substring( 0, address.indexOf( "." ) ) ) * 16;
            String bit = address.substring( address.indexOf( "." ) + 1 );
            if (bit.contains( "A" ) || bit.contains( "B" ) || bit.contains( "C" ) || bit.contains( "D" ) || bit.contains( "E" ) || bit.contains( "F" ))
            {
                add += Integer.parseInt( bit, 16 );
            }
            else
            {
                add += Integer.parseInt( bit );
            }
        }
        return add;
    }

    /**
     * 解析数据地址，解析出地址类型，起始地址
     * @param address 数据地址
     * @return 解析出地址类型，起始地址
     */
    public static OperateResultExTwo<String, Integer> AnalysisAddress(String address )
    {
        OperateResultExTwo<String, Integer> result = new OperateResultExTwo<String, Integer>( );
        try
        {
            result.Content2 = 0;
            if (address.startsWith( "IX" ) || address.startsWith( "ix" ))
            {
                result.Content1 = "IX";
                result.Content2 = Integer.parseInt( address.substring( 2 ) );
            }
            else if (address.startsWith( "IY" ) || address.startsWith( "iy" ))
            {
                result.Content1 = "IY";
                result.Content2 = Integer.parseInt( address.substring( 2 ) );
            }
            else if (address.startsWith( "ID" ) || address.startsWith( "id" ))
            {
                result.Content1 = "ID";
                result.Content2 = Integer.parseInt( address.substring( 2 ) );
            }
            else if (address.startsWith( "SR" ) || address.startsWith( "sr" ))
            {
                result.Content1 = "SR";
                result.Content2 = CalculateComplexAddress( address.substring( 2 ) );
            }
            else if (address.startsWith( "LD" ) || address.startsWith( "ld" ))
            {
                result.Content1 = "LD";
                result.Content2 = Integer.parseInt( address.substring( 2 ) );
            }
            else if (address.charAt(0)== 'X' || address.charAt(0) == 'x')
            {
                result.Content1 = "X";
                result.Content2 = CalculateComplexAddress( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'Y' || address.charAt(0) == 'y')
            {
                result.Content1 = "Y";
                result.Content2 = CalculateComplexAddress( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'R' || address.charAt(0) == 'r')
            {
                result.Content1 = "R";
                result.Content2 = CalculateComplexAddress( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'T' || address.charAt(0) == 't')
            {
                result.Content1 = "T";
                result.Content2 = Integer.parseInt( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'C' || address.charAt(0) == 'c')
            {
                result.Content1 = "C";
                result.Content2 = Integer.parseInt( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'L' || address.charAt(0) == 'l')
            {
                result.Content1 = "L";
                result.Content2 = CalculateComplexAddress( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'D' || address.charAt(0) == 'd')
            {
                result.Content1 = "D";
                result.Content2 = Integer.parseInt( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'F' || address.charAt(0) == 'f')
            {
                result.Content1 = "F";
                result.Content2 = Integer.parseInt( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'S' || address.charAt(0) == 's')
            {
                result.Content1 = "S";
                result.Content2 = Integer.parseInt( address.substring( 1 ) );
            }
            else if (address.charAt(0) == 'K' || address.charAt(0) == 'k')
            {
                result.Content1 = "K";
                result.Content2 = Integer.parseInt( address.substring( 1 ) );
            }
            else
            {
                throw new Exception( I18n.errorConst.NotSupportedDataType() );
            }
        }
        catch (Exception ex)
        {
            result.Message = ex.getMessage();
            return result;
        }

        result.IsSuccess = true;
        return result;
    }

    /**
     * 创建读取离散触点的报文指令
     * @param station 站号信息
     * @param address 地址信息
     * @return 包含是否成功的结果对象
     */
    public static OperateResultExOne<byte[]> BuildReadOneCoil( byte station, String address )
    {
        // 参数检查
        if (address == null) return new OperateResultExOne<byte[]>( "address is not allowed null" );
        if (address.length() < 1 || address.length() > 8) return new OperateResultExOne<byte[]>( "length must be 1-8" );

        StringBuilder sb = new StringBuilder( "%" );
        sb.append( String.format( "%02x", station ) );
        sb.append( "#RCS" );

        // 解析地址
        OperateResultExTwo<String, Integer> analysis = AnalysisAddress( address );
        if (!analysis.IsSuccess) return OperateResultExOne.CreateFailedResult(analysis );

        sb.append( analysis.Content1 );
        if (analysis.Content1.equals("X") || analysis.Content1.equals("Y") || analysis.Content1.equals("R") || analysis.Content1.equals("L"))
        {
            sb.append( String.format( "%03d", analysis.Content2 / 16) );
            sb.append( String.format( "%01x", analysis.Content2 % 16) );
        }
        else if (analysis.Content1.equals("T") || analysis.Content1.equals("C"))
        {
            sb.append( "0" );
            sb.append( String.format( "%03d", analysis.Content2 ) );
        }
        else
        {
            return new OperateResultExOne<byte[]>( I18n.errorConst.NotSupportedDataType() );
        }

        sb.append( CalculateCrc( sb ) );
        sb.append( (char) 0x0D );

        return OperateResultExOne.CreateSuccessResult( ByteUtil.getBytes( sb.toString( ), "ascii" ) );
    }

    /**
     * 创建写入离散触点的报文指令
     * @param station 站号信息
     * @param address 地址信息
     * @param value bool值数组
     * @return 包含是否成功的结果对象
     */
    public static OperateResultExOne<byte[]> BuildWriteOneCoil( byte station, String address, boolean value )
    {
        // 参数检查
        StringBuilder sb = new StringBuilder( "%" );
        sb.append( String.format( "%02x", station ) );
        sb.append( "#WCS" );

        // 解析地址
        OperateResultExTwo<String, Integer>  analysis = AnalysisAddress( address );
        if (!analysis.IsSuccess) return OperateResultExOne.CreateFailedResult( analysis );

        sb.append( analysis.Content1 );
        if (analysis.Content1.equals("X") || analysis.Content1.equals("Y") || analysis.Content1.equals("R") || analysis.Content1.equals("L"))
        {
            sb.append( String.format( "%03d", analysis.Content2 / 16) );
            sb.append( String.format( "%01x", analysis.Content2 % 16) );
        }
        else if (analysis.Content1.equals("T") || analysis.Content1.equals("C"))
        {
            sb.append( "0" );
            sb.append( String.format( "%03d", analysis.Content2 ) );
        }
        else
        {
            return new OperateResultExOne<byte[]>( I18n.errorConst.NotSupportedDataType() );
        }

        sb.append( value ? '1' : '0' );

        sb.append( CalculateCrc( sb ) );
        sb.append( (char) 0x0D );

        return OperateResultExOne.CreateSuccessResult( ByteUtil.getBytes( sb.toString( ), "ascii" ) );
    }

    /**
     * 创建批量读取触点的报文指令
     * @param station 站号信息
     * @param address 地址信息
     * @param length 数据长度
     * @return 包含是否成功的结果对象
     */
    public static OperateResultExOne<byte[]> BuildReadCommand( byte station, String address, int length )
    {
        // 参数检查
        if (address == null) return new OperateResultExOne<byte[]>( I18n.errorConst.PanasonicAddressParameterCannotBeNull() );

        // 解析地址
        OperateResultExTwo<String, Integer> analysis = AnalysisAddress( address );
        if (!analysis.IsSuccess) return OperateResultExOne.CreateFailedResult( analysis );

        StringBuilder sb = new StringBuilder( "%" );
        sb.append( String.format( "%02x", station ) );
        sb.append( "#" );

        if (analysis.Content1.equals("X") || analysis.Content1.equals("Y") || analysis.Content1.equals("R") || analysis.Content1.equals("L"))
        {
            sb.append( "RCC" );
            sb.append( analysis.Content1 );
            sb.append( String.format( "%04d", analysis.Content2 ) );
            sb.append( String.format( "%04d", (analysis.Content2 + length - 1) ) );
        }
        else if (analysis.Content1.equals("D") || analysis.Content1.equals("LD") || analysis.Content1.equals("F"))
        {
            sb.append( "RD" );
            sb.append( analysis.Content1.substring(0, 1) );
            sb.append( String.format( "%05d", analysis.Content2 ) );
            sb.append( String.format( "%05d", (analysis.Content2 + length - 1) ) );
        }
        else if (analysis.Content1.equals("IX") || analysis.Content1.equals("IY") || analysis.Content1.equals("ID"))
        {
            sb.append( "RD" );
            sb.append( analysis.Content1 );
            sb.append( "000000000" );
        }
        else if (analysis.Content1.equals("C") || analysis.Content1.equals("T"))
        {
            sb.append( "RS" );
            sb.append( String.format( "%04d", analysis.Content2 ) );
            sb.append( String.format( "%04d", (analysis.Content2 + length - 1) ) );
        }
        else
        {
            return new OperateResultExOne<byte[]>( I18n.errorConst.NotSupportedDataType() );
        }

        sb.append( CalculateCrc( sb ) );
        sb.append( (char) 0x0D );

        return OperateResultExOne.CreateSuccessResult( ByteUtil.getBytes( sb.toString( ), "ascii" ) );
    }


    public static OperateResultExOne<byte[]> BuildWriteCommand( byte station, String address, byte[] values ){
        return BuildWriteCommand(station, address, values, (short) -1);
    }

    /**
     * 创建批量读取触点的报文指令
     * @param station 设备站号
     * @param address 地址信息
     * @param values 数据值
     * @param length 数据长度
     * @return 包含是否成功的结果对象
     */
    public static OperateResultExOne<byte[]> BuildWriteCommand( byte station, String address, byte[] values, short length )
    {
        // 参数检查
        if (address == null) return new OperateResultExOne<byte[]>( I18n.errorConst.PanasonicAddressParameterCannotBeNull() );

        // 解析地址
        OperateResultExTwo<String, Integer> analysis = AnalysisAddress( address );
        if (!analysis.IsSuccess) return OperateResultExOne.CreateFailedResult( analysis );

        // 确保偶数长度
        values = SoftBasic.ArrayExpandToLengthEven( values );
        if (length == -1) length = (short)(values.length / 2);

        StringBuilder sb = new StringBuilder( "%" );
        sb.append( String.format( "%02x", station ) );
        sb.append( "#" );

        if (analysis.Content1.equals("X") || analysis.Content1.equals("Y") || analysis.Content1.equals("R") || analysis.Content1.equals("L"))
        {
            sb.append( "WCC" );
            sb.append( analysis.Content1 );
            sb.append( String.format( "%04d", analysis.Content2 ) );
            sb.append( String.format( "%04d", (analysis.Content2 + length - 1) ) );
        }
        else if (analysis.Content1.equals("D") || analysis.Content1.equals("LD") || analysis.Content1.equals("F"))
        {
            sb.append( "WD" );
            sb.append( analysis.Content1.substring(0, 1) );
            sb.append( String.format( "%05d", analysis.Content2 ) );
            sb.append( String.format( "%05d", (analysis.Content2 + length - 1) ) );
        }
        else if (analysis.Content1.equals("IX") || analysis.Content1.equals("IY") || analysis.Content1.equals("ID"))
        {
            sb.append( "WD" );
            sb.append( analysis.Content1 );
            sb.append( String.format( "%09d", analysis.Content2 ) );
            sb.append( String.format( "%09d", (analysis.Content2 + length - 1) ) );
        }
        else if (analysis.Content1.equals("C") || analysis.Content1.equals("T"))
        {
            sb.append( "WS" );
            sb.append( String.format( "%04d", analysis.Content2 ) );
            sb.append( String.format( "%04d", (analysis.Content2 + length - 1) ) );
        }

        sb.append( SoftBasic.ByteToHexString( values ) );

        sb.append( CalculateCrc( sb ) );
        sb.append( (char) 0x0D );

        return OperateResultExOne.CreateSuccessResult( ByteUtil.getBytes( sb.toString( ), "ascii" ) );
    }

    /**
     * 检查从PLC反馈的数据，并返回正确的数据内容
     * @param response 反馈信号
     * @return 是否成功的结果信息
     */
    public static OperateResultExOne<byte[]> ExtraActualData( byte[] response )
    {
        if (response.length < 9) return new OperateResultExOne<byte[]>( I18n.errorConst.PanasonicReceiveLengthMustLargerThan9() );

        if (response[3] == '$')
        {
            byte[] data = new byte[response.length - 9];
            if (data.length > 0)
            {
                System.arraycopy( response, 6, data, 0, data.length );
                data = SoftBasic.HexStringToBytes( ByteUtil.getString( data, "US-ASCII" ) );
            }
            return OperateResultExOne.CreateSuccessResult( data );
        }
        else if (response[3] == '!')
        {
            int err = Integer.parseInt( ByteUtil.getString( response, 4, 2, "US-ASCII" ) );
            return new OperateResultExOne<byte[]>( err, GetErrorDescription( err ) );
        }
        else
        {
            return new OperateResultExOne<byte[]>( I18n.errorConst.UnknownError() );
        }
    }

    /**
     * 检查从PLC反馈的数据，并返回正确的数据内容
     * @param response 反馈信号
     * @return 是否成功的结果信息
     */
    public static OperateResultExOne<Boolean> ExtraActualBool( byte[] response )
    {
        if (response.length < 9) return new OperateResultExOne<Boolean>( I18n.errorConst.PanasonicReceiveLengthMustLargerThan9() );

        if (response[3] == '$')
        {
            return OperateResultExOne.CreateSuccessResult( response[6] == 0x31 );
        }
        else if (response[3] == '!')
        {
            int err = Integer.parseInt( ByteUtil.getString( response, 4, 2, "US-ASCII" ) );
            return new OperateResultExOne<Boolean>( err, GetErrorDescription( err ) );
        }
        else
        {
            return new OperateResultExOne<Boolean>( I18n.errorConst.UnknownError() );
        }
    }

    /**
     * 根据错误码获取到错误描述
     * @param err 错误代码
     * @return 字符信息
     */
    public static String GetErrorDescription( int err )
    {
        switch (err)
        {
            case 20: return I18n.errorConst.PanasonicMewStatus20();
            case 21: return I18n.errorConst.PanasonicMewStatus21();
            case 22: return I18n.errorConst.PanasonicMewStatus22();
            case 23: return I18n.errorConst.PanasonicMewStatus23();
            case 24: return I18n.errorConst.PanasonicMewStatus24();
            case 25: return I18n.errorConst.PanasonicMewStatus25();
            case 26: return I18n.errorConst.PanasonicMewStatus26();
            case 27: return I18n.errorConst.PanasonicMewStatus27();
            case 28: return I18n.errorConst.PanasonicMewStatus28();
            case 29: return I18n.errorConst.PanasonicMewStatus29();
            case 30: return I18n.errorConst.PanasonicMewStatus30();
            case 40: return I18n.errorConst.PanasonicMewStatus40();
            case 41: return I18n.errorConst.PanasonicMewStatus41();
            case 42: return I18n.errorConst.PanasonicMewStatus42();
            case 43: return I18n.errorConst.PanasonicMewStatus43();
            case 50: return I18n.errorConst.PanasonicMewStatus50();
            case 51: return I18n.errorConst.PanasonicMewStatus51();
            case 52: return I18n.errorConst.PanasonicMewStatus52();
            case 53: return I18n.errorConst.PanasonicMewStatus53();
            case 60: return I18n.errorConst.PanasonicMewStatus60();
            case 61: return I18n.errorConst.PanasonicMewStatus61();
            case 62: return I18n.errorConst.PanasonicMewStatus62();
            case 63: return I18n.errorConst.PanasonicMewStatus63();
            case 65: return I18n.errorConst.PanasonicMewStatus65();
            case 66: return I18n.errorConst.PanasonicMewStatus66();
            case 67: return I18n.errorConst.PanasonicMewStatus67();
            default: return I18n.errorConst.UnknownError();
        }
    }
}

