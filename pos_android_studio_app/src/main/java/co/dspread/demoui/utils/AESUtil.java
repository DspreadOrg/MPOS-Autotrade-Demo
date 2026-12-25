//package com.dspread.mydemoui.utils;
//
//import android.annotation.SuppressLint;
//
//import com.dspread.xpos.Util;
//import com.dspread.xpos.utils.CryptoProvider;
//
////import org.bouncycastle.crypto.macs.CMac;
////import org.bouncycastle.crypto.params.KeyParameter;
//
//import java.security.SecureRandom;
//
//import javax.crypto.Cipher;
//import javax.crypto.KeyGenerator;
//import javax.crypto.SecretKey;
//import javax.crypto.spec.IvParameterSpec;
//import javax.crypto.spec.SecretKeySpec;
//
///**
// * Time:2020/3/30
// * Description:AES utils
// * @author Qianmeng Chen
// */
//public class AESUtil {
//    private final static String HEX = "0123456789ABCDEFFEDCBA9876543210";
//    /**
//     * AES是加密方式 CBC是工作模式 PKCS5Padding是填充模式
//     *
//    */
//    private  static final String ECB_PKCS5_PADDING = "AES/ECB/NoPadding";
//    private  static final String CBC_PKCS5_PADDING = "AES/CBC/NoPadding";
//    /**
//     *AES 加密
//     */
//    private  static final String AES = "AES";
//    /**
//     * SHA1PRNG 强随机种子算法, 要区别4.2以上版本的调用方法
//     */
//    private  static final String  SHA1PRNG="SHA1PRNG";
//    /**
//     * generate the random key生成随机数，可以当做动态的密钥 加密和解密的密钥必须一致，不然将不能解密
//     */
//    public static String generateKey() {
//        try {
//            SecureRandom localSecureRandom = SecureRandom.getInstance(SHA1PRNG);
//            byte[] bytes_key = new byte[24];
//            localSecureRandom.nextBytes(bytes_key);
//            String str_key = Util.byteArray2Hex(bytes_key);
//            return str_key;
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    /**
//     * @author DH
//     * @description //calcuate the AEC CMAC
//     * @createTime  2024/5/29 10:58
//     * @param
//     * @return
//     */
//    public static String Aes_Cmac(byte[] key, byte[] message) {
//        // 将密钥K转换为KeyParameter类型
//        KeyParameter keyParam = new KeyParameter(key);
//
//        // 创建CMAC对象，使用AES算法
//        CMac cmac = new CMac(new org.bouncycastle.crypto.engines.AESEngine(), 16 * 8); // AES-128
//        cmac.init(keyParam);
//
//        // 进行CMAC处理
//        cmac.update(message, 0, message.length);
//
//        // 获取计算出的MAC值
//        byte[] mac = new byte[cmac.getMacSize()];
//        cmac.doFinal(mac, 0);
//        String hexMac = Util.byteArray2Hex(mac);
//        return hexMac;
//    }
//
//    /**
//     * 加密
//     */
//    public static String encrypt(String key, String cleartext) {
//        try {
//            byte[] result = encrypt(key, Util.HexStringToByteArray(cleartext));
//            return Util.byteArray2Hex(result);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    public static String encryptTest(String data, String key) {
//        String ivString = "00000000000000000000000000000000";
////偏移量
//        byte[] iv = Util.HexStringToByteArray(ivString);
//        try {
//            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
//            int blockSize = cipher.getBlockSize();
//            byte[] dataBytes = Util.HexStringToByteArray(data);
//            int length = dataBytes.length;
////计算需填充长度
//            if (length % blockSize != 0) {
//                length = length + (blockSize - (length % blockSize));
//            }
//            byte[] plaintext = new byte[length];
////填充
//            System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);
//            SecretKeySpec keySpec = new SecretKeySpec(Util.HexStringToByteArray(key), "AES");
////设置偏移量参数
//            IvParameterSpec ivSpec = new IvParameterSpec(iv);
//            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
//            byte[] encryped = cipher.doFinal(plaintext);
//            return Util.byteArray2Hex(encryped);
//        } catch (Exception e) {
//// TODO Auto-generated catch block
//            e.printStackTrace();
//            return null;
//        }
//    }
//
//    /**
//     * 加密
//     */
//    public static String encryptCBC(String key, String cleartext) {
//        try {
//            byte[] result = encryptCB(key, Util.HexStringToByteArray(cleartext));
//            return Util.byteArray2Hex(result);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    /**
//     * 加密
//     */
//    public static byte[] encryptCB(String key, byte[] clear) throws Exception {
////        byte[] raw = getRawKey(Util.HexStringToByteArray(key));
//        byte[] raw = (Util.HexStringToByteArray(key));
//        System.out.println("raw "+Util.byteArray2Hex(raw));
//        //如果密钥是固定的16位，就不需要第一个方法
//        SecretKeySpec skeySpec = new SecretKeySpec(raw, AES);
//        byte[] ivBytes = new byte[16];
//        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
//        Cipher cipher = Cipher.getInstance(CBC_PKCS5_PADDING);
//        cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivSpec);
//        byte[] encrypted = cipher.doFinal(clear);
//        return encrypted;
//    }
//
//    /**
//     * 加密
//     */
//    public static byte[] encrypt(String key, byte[] clear) throws Exception {
////        byte[] raw = getRawKey(Util.HexStringToByteArray(key));
//        byte[] raw = (Util.HexStringToByteArray(key));
//        System.out.println("raw "+Util.byteArray2Hex(raw));
//        //如果密钥是固定的16位，就不需要第一个方法
//        SecretKeySpec skeySpec = new SecretKeySpec(raw, AES);
//        Cipher cipher = Cipher.getInstance(ECB_PKCS5_PADDING);
//        cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
//        byte[] encrypted = cipher.doFinal(clear);
//        return encrypted;
//    }
//
//    /**
//     * 密钥长度不确定，没有限制需要做处理
//     * @param
//     */
//    @SuppressLint("DeletedProvider")
//    private static byte[] getRawKey(byte[] seed) throws Exception {
//        KeyGenerator kgen = KeyGenerator.getInstance(AES);
//        //for android
//        SecureRandom sr = null;
//        // 在4.2以上版本中，SecureRandom获取方式发生了改变
//        if (android.os.Build.VERSION.SDK_INT >= 17) {
//            sr = SecureRandom.getInstance(SHA1PRNG, new CryptoProvider());
//        } else {
//            sr = SecureRandom.getInstance(SHA1PRNG);
//        }
//        // for Java
//        // secureRandom = SecureRandom.getInstance(SHA1PRNG);
//        sr.setSeed(seed);
//        //256 bits or 128 bits,192bits
//        kgen.init(192, sr);
//        //AES中128位密钥版本有10个加密循环，192比特密钥版本有12个加密循环，256比特密钥版本则有14个加密循环。
//        SecretKey skey = kgen.generateKey();
//        byte[] raw = skey.getEncoded();
//        return raw;
//    }
//
//    /*
//     * 解密
//     */
//    public static String decrypt(String key, String encrypted) {
//        try {
//            byte[] a = Util.HexStringToByteArray(encrypted);
//            System.out.println("en2 ="+Util.byteArray2Hex(a));
//            byte[] result = decrypt(key, a);
//
//            return Util.byteArray2Hex(result);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    public static String decrypt(byte[] content, String password) {
//        try {
//            KeyGenerator kgen = KeyGenerator.getInstance("AES");// 创建AES的Key生产者
//            kgen.init(192, new SecureRandom(Util.HexStringToByteArray(password)));
//            SecretKey secretKey = kgen.generateKey();// 根据用户密码，生成一个密钥
//            byte[] enCodeFormat = secretKey.getEncoded();// 返回基本编码格式的密钥
//
//            SecretKeySpec key = new SecretKeySpec(enCodeFormat, "AES");// 转换为AES专用密钥
//            Cipher cipher = Cipher.getInstance(ECB_PKCS5_PADDING);// 创建密码器
//            cipher.init(Cipher.DECRYPT_MODE, key);// 初始化为解密模式的密码器
//            byte[] result = cipher.doFinal(content);
//            return Util.byteArray2Hex(result); // 明文
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    /*
//     * 解密
//     */
//    public static byte[] decrypt(String key, byte[] encrypted) throws Exception {
////        byte[] raw = getRawKey(Util.HexStringToByteArray(key));
//        byte[] raw = Util.HexStringToByteArray(key);
//        SecretKeySpec skeySpec = new SecretKeySpec(raw, AES);
//        Cipher cipher = Cipher.getInstance(ECB_PKCS5_PADDING);
//        cipher.init(Cipher.DECRYPT_MODE, skeySpec);
//        byte[] decrypted = cipher.doFinal(encrypted);
//        return decrypted;
//    }
//
//    public static void main(String[] args) {
////        System.out.println("generateKey() = "+generateKey()+"  ");
//        String key = "2079A5430527F9823657D3D2D95DFEFF819006AF64D81B53";
////        String entryD = encrypt(key,"447777AAAAAAAAAAc6e4a7550eeded0c");
////        System.out.println("encrypt = "+entryD);
//        String data = "4DA7145C6E59B699667C9606896F45E7C7D75FEB1BD5EBD7";
//        System.out.println("decrypt = "+encrypt(key,data));
////        System.out.println("decrypt = "+generateKey());
////        System.out.println("decrypt = "+decrypt(Util.HexStringToByteArray(data),key));
//    }
//}
