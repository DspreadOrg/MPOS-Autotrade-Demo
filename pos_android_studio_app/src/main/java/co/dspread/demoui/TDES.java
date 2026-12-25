package co.dspread.demoui;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class TDES {
	
	public static byte[] desEncypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException {
        SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        Cipher cipher = Cipher.getInstance("DES/ECB/NoPadding", new BouncyCastleProvider());
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] cipherText = new byte[cipher.getOutputSize(input.length)];
        int ctLength = cipher.update(input, 0, input.length, cipherText, 0);
        ctLength += cipher.doFinal(cipherText, ctLength);
        return cipherText;
	}
	
	public static byte[] desDecrypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException {
		SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        Cipher cipher = Cipher.getInstance("DES/ECB/NoPadding", new BouncyCastleProvider());
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] plainText = new byte[cipher.getOutputSize(input.length)];
        int ptLength = cipher.update(input, 0, input.length, plainText, 0);    
        ptLength += cipher.doFinal(plainText, ptLength); 
		return plainText;
	}
	
	public static byte[] tdesEncypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException {
        SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        Cipher cipher = Cipher.getInstance("DESede/ECB/NoPadding", new BouncyCastleProvider());
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] cipherText = new byte[cipher.getOutputSize(input.length)];
        int ctLength = cipher.update(input, 0, input.length, cipherText, 0);
        ctLength += cipher.doFinal(cipherText, ctLength);
        return cipherText;
	}
	
	public static byte[] tdesDecrypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException {
		SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        Cipher cipher = Cipher.getInstance("DESede/ECB/NoPadding", new BouncyCastleProvider());
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] plainText = new byte[cipher.getOutputSize(input.length)];
        int ptLength = cipher.update(input, 0, input.length, plainText, 0);    
        ptLength += cipher.doFinal(plainText, ptLength); 
		return plainText;
	}
	
	public static byte[] tdesCBCEncypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException, InvalidAlgorithmParameterException {
        SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        Cipher cipher = Cipher.getInstance("DESede/CBC/NoPadding", new BouncyCastleProvider());
        byte[] iv = new byte[]{0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0};
        cipher.init(Cipher.ENCRYPT_MODE, key,new IvParameterSpec(iv));
        byte[] cipherText = new byte[cipher.getOutputSize(input.length)];
        //int ctLength = cipher.update(input, 0, input.length, cipherText, 0);
        cipherText=cipher.doFinal(input);
        return cipherText;
	}
	
	public static byte[] tdesCBCDecrypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException, InvalidAlgorithmParameterException {
		SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        Cipher cipher = Cipher.getInstance("DESede/CBC/NoPadding", new BouncyCastleProvider());        
        byte[] iv = new byte[]{0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0};
        cipher.init(Cipher.DECRYPT_MODE, key,new IvParameterSpec(iv));
        byte[] plainText = new byte[cipher.getOutputSize(input.length)];
        int ptLength = cipher.update(input, 0, input.length, plainText, 0);    
        ptLength += cipher.doFinal(plainText, ptLength); 
		return plainText;
	}	
	
	public static byte[] tdesECBEncypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException, InvalidAlgorithmParameterException {
        SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        Cipher cipher = Cipher.getInstance("DESede/ECB/NoPadding", new BouncyCastleProvider());
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] cipherText = new byte[cipher.getOutputSize(input.length)];
        int ctLength = cipher.update(input, 0, input.length, cipherText, 0);
        ctLength += cipher.doFinal(cipherText, ctLength);
        return cipherText;
	}	
	
	public static byte[] tdesECBDecrypt(byte[] keyBytes,byte[] input) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException, InvalidAlgorithmParameterException {
        System.out.println("-------->plainText plainText:" );
        SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");
        System.out.println("-------->plainText plainText 1111:" );
        Cipher cipher = Cipher.getInstance("DESede/ECB/NoPadding", new BouncyCastleProvider());
        cipher.init(Cipher.DECRYPT_MODE, key);
        System.out.println("-------->plainText plainText 1111:" );
        byte[] plainText = new byte[cipher.getOutputSize(input.length)];
        int ptLength = cipher.update(input, 0, input.length, plainText, 0);
        System.out.println("-------->plainText plainText 222:" );
        //System.out.println(RSA.byteArrayToString(plainText));
        ptLength += cipher.doFinal(plainText, ptLength);

		return plainText;
	}	
	
	
	public static void main(String[] args) {
		byte[]  input = new byte[] { 
                0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 
                0x08, 0x09, 0x0a, 0x0b, 0x0c, 0x0d, 0x0e, 0x0f,
                0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07};
        byte[] deskeyBytes = new byte[] { 
                0x01, 0x23, 0x45, 0x67, (byte)0x89, (byte)0xab, (byte)0xcd, (byte)0xef};
        byte[] tdeskeyBytes = new byte[] { 
                0x01, 0x23, 0x45, 0x67, (byte)0x89, (byte)0xab, (byte)0xcd, (byte)0xef,
                0x01, 0x23, 0x45, 0x67, (byte)0x89, (byte)0xab, (byte)0xcd, (byte)0xef};
        
        try {
			byte[] e = TDES.desEncypt(deskeyBytes, input);
			System.out.println("des_cipher : " + Utils.toHex(e, e.length) + " bytes: " + e.length);
			
			byte[] de = TDES.desDecrypt(deskeyBytes, e);
			System.out.println("des_plain : " + Utils.toHex(de, de.length) + " bytes: " + de.length);
			
			e = TDES.tdesEncypt(tdeskeyBytes, input);
			System.out.println("des_cipher : " + Utils.toHex(e, e.length) + " bytes: " + e.length);
			
			de = TDES.tdesDecrypt(tdeskeyBytes, e);
			System.out.println("des_plain : " + Utils.toHex(de, de.length) + " bytes: " + de.length);
			
			e = TDES.tdesCBCEncypt(tdeskeyBytes, input);
			System.out.println("cbc_des_cipher : " + Utils.toHex(e, e.length) + " bytes: " + e.length);
			
			de = TDES.tdesCBCDecrypt(tdeskeyBytes, e);
			System.out.println("cbc_des_plain : " + Utils.toHex(de, de.length) + " bytes: " + de.length);
			byte[] ipenen = {(byte)0x93,(byte)0xD6,0x7D,0x62,0x33,0x7B,0x36,(byte)0xF0,(byte)0xD7,0x39,0x66,0x3C,(byte)0xAB,(byte)0xEE,(byte)0xFD,0x3C};
			byte[] tmk = new byte[]{0x5F,(byte)0x8B,0x2B,(byte)0x88,0x18,(byte)0x96,0x6C,0x5C,(byte)0xD4,(byte)0xCC,0x39,0x3A,(byte)0xF9,(byte)0xFC,0x77,0x22};
			e = TDES.tdesECBEncypt(tmk, ipenen);
			System.out.println("ecb_des_cipher : " + Utils.toHex(e, e.length) + " bytes: " + e.length);
			
			de = TDES.tdesECBDecrypt(tmk, ipenen);
			System.out.println("ecb_des_plain : " + Utils.toHex(de, de.length) + " bytes: " + de.length);
			
		}catch (Exception e) {
			e.printStackTrace();
		}
	}
}
